package com.schoolmanagement.app.repositories;

/**
 * Simple callback interface for asynchronous repository operations.
 *
 * @param <T> The type of data returned when the operation succeeds.
 */
public interface RepositoryCallback<T> {
    void onSuccess(T result);
    void onError(String message);
}
