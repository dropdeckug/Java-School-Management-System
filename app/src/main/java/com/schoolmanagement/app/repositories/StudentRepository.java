package com.schoolmanagement.app.repositories;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.schoolmanagement.app.models.Student;
import com.schoolmanagement.app.utils.SupabaseClient;

import java.util.ArrayList;
import java.util.List;

/**
 * Handles all Supabase database operations for Student records.
 */
public class StudentRepository {

    private static final String STUDENT_SELECT =
            "id,first_name,last_name,admission_number,class_id,parent_id,"
                    + "school_classes(class_name),"
                    + "parents(first_name,last_name,phone_number)";

    private final SupabaseClient client;

    public StudentRepository() {
        this.client = SupabaseClient.getInstance();
    }

    public void getAllStudents(RepositoryCallback<List<Student>> callback) {
        String query = "students?select=" + STUDENT_SELECT + "&order=first_name.asc";
        client.get(query, new SupabaseClient.ApiCallback() {
            @Override
            public void onSuccess(String responseBody) {
                try {
                    callback.onSuccess(parseStudentList(responseBody));
                } catch (Exception e) {
                    callback.onError("Failed to parse students: " + e.getMessage());
                }
            }

            @Override
            public void onError(String errorMessage) {
                callback.onError(errorMessage);
            }
        });
    }

    public void getStudentsByClassId(String classId, RepositoryCallback<List<Student>> callback) {
        String query = "students?select=" + STUDENT_SELECT + "&class_id=eq." + classId + "&order=first_name.asc";
        client.get(query, new SupabaseClient.ApiCallback() {
            @Override
            public void onSuccess(String responseBody) {
                try {
                    callback.onSuccess(parseStudentList(responseBody));
                } catch (Exception e) {
                    callback.onError("Failed to parse class students: " + e.getMessage());
                }
            }

            @Override
            public void onError(String errorMessage) {
                callback.onError(errorMessage);
            }
        });
    }

    public void getStudentsByParentId(String parentId, RepositoryCallback<List<Student>> callback) {
        String query = "students?select=" + STUDENT_SELECT + "&parent_id=eq." + parentId + "&order=first_name.asc";
        client.get(query, new SupabaseClient.ApiCallback() {
            @Override
            public void onSuccess(String responseBody) {
                try {
                    callback.onSuccess(parseStudentList(responseBody));
                } catch (Exception e) {
                    callback.onError("Failed to parse parent's students: " + e.getMessage());
                }
            }

            @Override
            public void onError(String errorMessage) {
                callback.onError(errorMessage);
            }
        });
    }

    public void createStudent(Student student, RepositoryCallback<Student> callback) {
        JsonObject payload = buildStudentPayload(student);
        client.post("students?select=" + STUDENT_SELECT, payload.toString(), new SupabaseClient.ApiCallback() {
            @Override
            public void onSuccess(String responseBody) {
                try {
                    List<Student> created = parseStudentList(responseBody);
                    if (!created.isEmpty()) {
                        callback.onSuccess(created.get(0));
                    } else {
                        callback.onError("Student was created, but no record was returned.");
                    }
                } catch (Exception e) {
                    callback.onError("Failed to parse created student: " + e.getMessage());
                }
            }

            @Override
            public void onError(String errorMessage) {
                callback.onError(errorMessage);
            }
        });
    }

    public void updateStudent(Student student, RepositoryCallback<Student> callback) {
        JsonObject payload = buildStudentPayload(student);
        String query = "students?id=eq." + student.getId() + "&select=" + STUDENT_SELECT;
        client.patch(query, payload.toString(), new SupabaseClient.ApiCallback() {
            @Override
            public void onSuccess(String responseBody) {
                try {
                    List<Student> updated = parseStudentList(responseBody);
                    if (!updated.isEmpty()) {
                        callback.onSuccess(updated.get(0));
                    } else {
                        callback.onSuccess(student);
                    }
                } catch (Exception e) {
                    callback.onError("Failed to parse updated student: " + e.getMessage());
                }
            }

            @Override
            public void onError(String errorMessage) {
                callback.onError(errorMessage);
            }
        });
    }

    public void deleteStudent(String studentId, RepositoryCallback<Void> callback) {
        String query = "students?id=eq." + studentId;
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

    private JsonObject buildStudentPayload(Student student) {
        JsonObject payload = new JsonObject();
        payload.addProperty("first_name", student.getFirstName().trim());
        payload.addProperty("last_name", student.getLastName().trim());
        payload.addProperty("admission_number", student.getAdmissionNumber().trim());

        if (student.isAssignedToClass()) {
            payload.addProperty("class_id", student.getClassId());
        } else {
            payload.add("class_id", JsonNull.INSTANCE);
        }

        if (student.hasAssignedParent()) {
            payload.addProperty("parent_id", student.getParentId());
        } else {
            payload.add("parent_id", JsonNull.INSTANCE);
        }
        return payload;
    }

    private List<Student> parseStudentList(String json) {
        List<Student> list = new ArrayList<>();
        JsonArray array = JsonParser.parseString(json).getAsJsonArray();
        for (JsonElement element : array) {
            JsonObject obj = element.getAsJsonObject();
            String id = getStringOrNull(obj, "id");
            String firstName = getStringOrNull(obj, "first_name");
            String lastName = getStringOrNull(obj, "last_name");
            String admissionNumber = getStringOrNull(obj, "admission_number");
            String classId = getStringOrNull(obj, "class_id");
            String parentId = getStringOrNull(obj, "parent_id");

            Student student = new Student(id, firstName, lastName, admissionNumber, classId, parentId);

            if (obj.has("school_classes") && obj.get("school_classes").isJsonObject()) {
                JsonObject classObj = obj.getAsJsonObject("school_classes");
                student.setClassName(getStringOrNull(classObj, "class_name"));
            }

            if (obj.has("parents") && obj.get("parents").isJsonObject()) {
                JsonObject parentObj = obj.getAsJsonObject("parents");
                String pFirst = getStringOrNull(parentObj, "first_name");
                String pLast = getStringOrNull(parentObj, "last_name");
                String fullName = ((pFirst != null ? pFirst : "") + " " + (pLast != null ? pLast : "")).trim();
                if (!fullName.isEmpty()) {
                    student.setParentName(fullName);
                }
                student.setParentPhone(getStringOrNull(parentObj, "phone_number"));
            }

            list.add(student);
        }
        return list;
    }

    private String getStringOrNull(JsonObject obj, String key) {
        return obj.has(key) && !obj.get(key).isJsonNull() ? obj.get(key).getAsString() : null;
    }
}
