package com.airtribe.meditrack.repository;

import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.validator.Validator;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;

public class Repository<T> {

    private final Map<String, T> storage = new ConcurrentHashMap<>();
    private final Function<T, String> idExtractor;

    public Repository(Function<T, String> idExtractor) {
        this.idExtractor = Objects.requireNonNull(idExtractor, "ID extractor must not be null");
    }

    public T add(T item) {
        Objects.requireNonNull(item, "Item must not be null");
        String id = Validator.requireNonBlank(idExtractor.apply(item), "Item ID");
        T existing = storage.putIfAbsent(id, item);
        if (existing != null) {
            throw new InvalidDataException("Item already exists with ID: " + id);
        }
        return item;
    }

    public T saveOrUpdate(T item) {
        Objects.requireNonNull(item, "Item must not be null");
        String id = Validator.requireNonBlank(idExtractor.apply(item), "Item ID");
        storage.put(id, item);
        return item;
    }

    public Optional<T> findById(String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(storage.get(id.trim()));
    }

    public List<T> findAll() {
        return new ArrayList<>(storage.values());
    }

    public List<T> filter(Predicate<T> predicate) {
        Objects.requireNonNull(predicate, "Filter predicate must not be null");
        return storage.values().stream()
                .filter(predicate)
                .toList();
    }

    public boolean removeById(String id) {
        if (id == null || id.isBlank()) {
            return false;
        }
        return storage.remove(id.trim()) != null;
    }

    public boolean exists(String id) {
        return id != null && storage.containsKey(id.trim());
    }

    public int count() {
        return storage.size();
    }

    public void clear() {
        storage.clear();
    }
}