package com.schoolmanagement.app.repositories;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.schoolmanagement.app.models.Parent;
import com.schoolmanagement.app.utils.SupabaseClient;

import java.util.ArrayList;
import java.util.List;

/**
 * Handles all Supabase database operations for Parent records.
 */
public class ParentRepository {

    private final SupabaseClient client;

    public ParentRepository() {
        this.client = SupabaseClient.getInstance();
    }

    public void getAllParents(RepositoryCallback<List<Parent>> callback) {
        String query = "parents?select=id,first_name,last_name,phone_number,email,address&order=first_name.asc";
        client.get(query, new SupabaseClient.ApiCallback() {
            @Override
            public void onSuccess(String responseBody) {
                try {
                    callback.onSuccess(parseParentList(responseBody));
                } catch (Exception e) {
                    callback.onError("Failed to parse parents: " + e.getMessage());
                }
            }

            @Override
            public void onError(String errorMessage) {
                callback.onError(errorMessage);
            }
        });
    }

    public void createParent(Parent parent, RepositoryCallback<Parent> callback) {
        JsonObject payload = buildParentPayload(parent);
        client.post("parents", payload.toString(), new SupabaseClient.ApiCallback() {
            @Override
            public void onSuccess(String responseBody) {
                try {
                    List<Parent> created = parseParentList(responseBody);
                    if (!created.isEmpty()) {
                        callback.onSuccess(created.get(0));
                    } else {
                        callback.onError("Parent was created, but no record was returned.");
                    }
                } catch (Exception e) {
                    callback.onError("Failed to parse created parent: " + e.getMessage());
                }
            }

            @Override
            public void onError(String errorMessage) {
                callback.onError(errorMessage);
            }
        });
    }

    public void updateParent(Parent parent, RepositoryCallback<Parent> callback) {
        JsonObject payload = buildParentPayload(parent);
        String query = "parents?id=eq." + parent.getId();
        client.patch(query, payload.toString(), new SupabaseClient.ApiCallback() {
            @Override
            public void onSuccess(String responseBody) {
                try {
                    List<Parent> updated = parseParentList(responseBody);
                    if (!updated.isEmpty()) {
                        callback.onSuccess(updated.get(0));
                    } else {
                        callback.onSuccess(parent);
                    }
                } catch (Exception e) {
                    callback.onError("Failed to parse updated parent: " + e.getMessage());
                }
            }

            @Override
            public void onError(String errorMessage) {
                callback.onError(errorMessage);
            }
        });
    }

    public void deleteParent(String parentId, RepositoryCallback<Void> callback) {
        String query = "parents?id=eq." + parentId;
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

    private JsonObject buildParentPayload(Parent parent) {
        JsonObject payload = new JsonObject();
        payload.addProperty("first_name", parent.getFirstName().trim());
        payload.addProperty("last_name", parent.getLastName().trim());
        payload.addProperty("phone_number", parent.getPhoneNumber().trim());

        if (parent.getEmail() != null && !parent.getEmail().trim().isEmpty()) {
            payload.addProperty("email", parent.getEmail().trim());
        } else {
            payload.add("email", JsonNull.INSTANCE);
        }

        if (parent.getAddress() != null && !parent.getAddress().trim().isEmpty()) {
            payload.addProperty("address", parent.getAddress().trim());
        } else {
            payload.add("address", JsonNull.INSTANCE);
        }
        return payload;
    }

    private List<Parent> parseParentList(String json) {
        List<Parent> list = new ArrayList<>();
        JsonArray array = JsonParser.parseString(json).getAsJsonArray();
        for (JsonElement element : array) {
            JsonObject obj = element.getAsJsonObject();
            String id = getStringOrNull(obj, "id");
            String firstName = getStringOrNull(obj, "first_name");
            String lastName = getStringOrNull(obj, "last_name");
            String phoneNumber = getStringOrNull(obj, "phone_number");
            String email = getStringOrNull(obj, "email");
            String address = getStringOrNull(obj, "address");
            list.add(new Parent(id, firstName, lastName, phoneNumber, email, address));
        }
        return list;
    }

    private String getStringOrNull(JsonObject obj, String key) {
        return obj.has(key) && !obj.get(key).isJsonNull() ? obj.get(key).getAsString() : null;
    }
}
