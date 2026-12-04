package com.schoolmanagement.app.repositories;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.schoolmanagement.app.models.Teacher;
import com.schoolmanagement.app.utils.SupabaseClient;

import java.util.ArrayList;
import java.util.List;

/**
 * Handles all Supabase database operations for Teacher records.
 * Keeps networking and JSON parsing separate from Activity UI code.
 */
public class TeacherRepository {

    private final SupabaseClient client;

    public TeacherRepository() {
        this.client = SupabaseClient.getInstance();
    }

    public void getAllTeachers(RepositoryCallback<List<Teacher>> callback) {
        String query = "teachers?select=id,first_name,last_name,subject&order=first_name.asc";
        client.get(query, new SupabaseClient.ApiCallback() {
            @Override
            public void onSuccess(String responseBody) {
                try {
                    List<Teacher> teachers = parseTeacherList(responseBody);
                    callback.onSuccess(teachers);
                } catch (Exception e) {
                    callback.onError("Failed to parse teachers: " + e.getMessage());
                }
            }

            @Override
            public void onError(String errorMessage) {
                callback.onError(errorMessage);
            }
        });
    }

    public void createTeacher(Teacher teacher, RepositoryCallback<Teacher> callback) {
        JsonObject payload = new JsonObject();
        payload.addProperty("first_name", teacher.getFirstName().trim());
        payload.addProperty("last_name", teacher.getLastName().trim());
        payload.addProperty("subject", teacher.getSubject().trim());

        client.post("teachers", payload.toString(), new SupabaseClient.ApiCallback() {
            @Override
            public void onSuccess(String responseBody) {
                try {
                    List<Teacher> created = parseTeacherList(responseBody);
                    if (!created.isEmpty()) {
                        callback.onSuccess(created.get(0));
                    } else {
                        callback.onError("Teacher was created, but no record was returned.");
                    }
                } catch (Exception e) {
                    callback.onError("Failed to parse created teacher: " + e.getMessage());
                }
            }

            @Override
            public void onError(String errorMessage) {
                callback.onError(errorMessage);
            }
        });
    }

    public void updateTeacher(Teacher teacher, RepositoryCallback<Teacher> callback) {
        JsonObject payload = new JsonObject();
        payload.addProperty("first_name", teacher.getFirstName().trim());
        payload.addProperty("last_name", teacher.getLastName().trim());
        payload.addProperty("subject", teacher.getSubject().trim());

        String query = "teachers?id=eq." + teacher.getId();
        client.patch(query, payload.toString(), new SupabaseClient.ApiCallback() {
            @Override
            public void onSuccess(String responseBody) {
                try {
                    List<Teacher> updated = parseTeacherList(responseBody);
                    if (!updated.isEmpty()) {
                        callback.onSuccess(updated.get(0));
                    } else {
                        callback.onSuccess(teacher);
                    }
                } catch (Exception e) {
                    callback.onError("Failed to parse updated teacher: " + e.getMessage());
                }
            }

            @Override
            public void onError(String errorMessage) {
                callback.onError(errorMessage);
            }
        });
    }

    public void deleteTeacher(String teacherId, RepositoryCallback<Void> callback) {
        String query = "teachers?id=eq." + teacherId;
        client.delete(query, new SupabaseClient.ApiCallback() {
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

    private List<Teacher> parseTeacherList(String json) {
        List<Teacher> list = new ArrayList<>();
        JsonArray array = JsonParser.parseString(json).getAsJsonArray();
        for (JsonElement element : array) {
            JsonObject obj = element.getAsJsonObject();
            String id = getStringOrNull(obj, "id");
            String firstName = getStringOrNull(obj, "first_name");
            String lastName = getStringOrNull(obj, "last_name");
            String subject = getStringOrNull(obj, "subject");
            list.add(new Teacher(id, firstName, lastName, subject));
        }
        return list;
    }

    private String getStringOrNull(JsonObject obj, String key) {
        return obj.has(key) && !obj.get(key).isJsonNull() ? obj.get(key).getAsString() : null;
    }
}
