package com.schoolmanagement.app.repositories;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.schoolmanagement.app.models.SchoolClass;
import com.schoolmanagement.app.utils.SupabaseClient;

import java.util.ArrayList;
import java.util.List;

/**
 * Handles all Supabase database operations for SchoolClass records.
 */
public class ClassRepository {

    private final SupabaseClient client;

    public ClassRepository() {
        this.client = SupabaseClient.getInstance();
    }

    public void getAllClasses(RepositoryCallback<List<SchoolClass>> callback) {
        // PostgREST foreign-key join fetches the responsible teacher's name alongside each class
        String query = "school_classes?select=id,class_name,teacher_id,teachers(first_name,last_name)&order=class_name.asc";
        client.get(query, new SupabaseClient.ApiCallback() {
            @Override
            public void onSuccess(String responseBody) {
                try {
                    callback.onSuccess(parseClassList(responseBody));
                } catch (Exception e) {
                    callback.onError("Failed to parse classes: " + e.getMessage());
                }
            }

            @Override
            public void onError(String errorMessage) {
                callback.onError(errorMessage);
            }
        });
    }

    public void createClass(SchoolClass schoolClass, RepositoryCallback<SchoolClass> callback) {
        JsonObject payload = new JsonObject();
        payload.addProperty("class_name", schoolClass.getClassName().trim());
        if (schoolClass.hasAssignedTeacher()) {
            payload.addProperty("teacher_id", schoolClass.getTeacherId());
        } else {
            payload.add("teacher_id", JsonNull.INSTANCE);
        }

        client.post("school_classes", payload.toString(), new SupabaseClient.ApiCallback() {
            @Override
            public void onSuccess(String responseBody) {
                try {
                    List<SchoolClass> created = parseClassList(responseBody);
                    if (!created.isEmpty()) {
                        callback.onSuccess(created.get(0));
                    } else {
                        callback.onError("Class was created, but no record was returned.");
                    }
                } catch (Exception e) {
                    callback.onError("Failed to parse created class: " + e.getMessage());
                }
            }

            @Override
            public void onError(String errorMessage) {
                callback.onError(errorMessage);
            }
        });
    }

    public void assignTeacherToClass(String classId, String teacherId, RepositoryCallback<Void> callback) {
        JsonObject payload = new JsonObject();
        if (teacherId != null && !teacherId.trim().isEmpty()) {
            payload.addProperty("teacher_id", teacherId);
        } else {
            payload.add("teacher_id", JsonNull.INSTANCE);
        }

        String query = "school_classes?id=eq." + classId;
        client.patch(query, payload.toString(), new SupabaseClient.ApiCallback() {
            @Override
            public void onSuccess(String responseBody) {
                callback.onSuccess(null);
            }

            @Override
            public void onError(String errorMessage) {
                callback.onError(errorMessage);
            }
        });
    }

    private List<SchoolClass> parseClassList(String json) {
        List<SchoolClass> list = new ArrayList<>();
        JsonArray array = JsonParser.parseString(json).getAsJsonArray();
        for (JsonElement element : array) {
            JsonObject obj = element.getAsJsonObject();
            String id = getStringOrNull(obj, "id");
            String className = getStringOrNull(obj, "class_name");
            String teacherId = getStringOrNull(obj, "teacher_id");

            SchoolClass schoolClass = new SchoolClass(id, className, teacherId);

            if (obj.has("teachers") && obj.get("teachers").isJsonObject()) {
                JsonObject teacherObj = obj.getAsJsonObject("teachers");
                String first = getStringOrNull(teacherObj, "first_name");
                String last = getStringOrNull(teacherObj, "last_name");
                String fullName = ((first != null ? first : "") + " " + (last != null ? last : "")).trim();
                if (!fullName.isEmpty()) {
                    schoolClass.setTeacherName(fullName);
                }
            }

            list.add(schoolClass);
        }
        return list;
    }

    private String getStringOrNull(JsonObject obj, String key) {
        return obj.has(key) && !obj.get(key).isJsonNull() ? obj.get(key).getAsString() : null;
    }
}
