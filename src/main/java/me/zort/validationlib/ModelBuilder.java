package me.zort.validationlib;

import me.zort.validationlib.rule.Rule;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * A builder class for creating a {@link Model}.
 *
 * @author ZorTik
 */
public final class ModelBuilder {
    private final List<ModelPathBuilder> pathBuilders;

    public final class ModelPathBuilder {
        private final String path;
        private final List<Rule> rules;

        private ModelPathBuilder(String path) {
            this.path = path;
            this.rules = new ArrayList<>();
        }

        /**
         * Adds a rule to the current path.
         *
         * @param rule the rule to add
         * @return this {@link ModelPathBuilder} instance
         * @throws NullPointerException if the rule is null
         */
        public ModelPathBuilder rule(Rule rule) {
            this.rules.add(rule);
            return this;
        }

        public ModelBuilder and() {
            return ModelBuilder.this;
        }
    }

    public ModelBuilder() {
        this.pathBuilders = new ArrayList<>();
    }

    /**
     * Adds a new path to the model builder.
     *
     * @param path the path to add
     * @return a {@link ModelPathBuilder} for adding rules to the specified path
     * @throws NullPointerException if the path is null
     * @throws IllegalArgumentException if the path is empty, starts or ends with a dot, or contains consecutive dots
     */
    public ModelPathBuilder path(String path) {
        validatePath(path);

        ModelPathBuilder pathBuilder = pathBuilders.stream()
                .filter(pb -> pb.path.equals(path))
                .findFirst()
                .orElse(null);
        if (pathBuilder != null) {
            // path already exists, return the existing path builder
            return pathBuilder;
        }

        pathBuilder = new ModelPathBuilder(path);
        pathBuilders.add(pathBuilder);
        return pathBuilder;
    }

    /**
     * Adds a new path to the model builder with the specified rules.
     *
     * @param path the path to add
     * @param rules the rules to apply to the path
     * @return this {@link ModelBuilder} instance
     * @throws NullPointerException if the path is null
     * @throws IllegalArgumentException if the path is empty, starts or ends with a dot, or contains consecutive dots
     */
    public ModelBuilder path(String path, Rule... rules) {
        validatePath(path);

        ModelPathBuilder pathBuilder = path(path);
        for (Rule rule : rules) {
            pathBuilder.rule(rule);
        }
        return this;
    }

    /**
     * Adds a new path to the model builder with the rules from the specified model.
     *
     * @param path the path to add
     * @param model the model containing the rules to apply to the path
     * @return this {@link ModelBuilder} instance
     * @throws NullPointerException if the path or model is null
     * @throws IllegalArgumentException if the path is empty, starts or ends with a dot, or contains consecutive dots
     */
    public ModelBuilder path(String path, Model model) {
        Objects.requireNonNull(model, "Model cannot be null");

        importPaths(model, path);
        return this;
    }

    public ModelBuilder importPaths(Model model) {
        return importPaths(model, null);
    }

    public ModelBuilder importPaths(Model model, @Nullable String prefix) {
        Objects.requireNonNull(model, "Model cannot be null");

        if (prefix != null) {
            validatePath(prefix);
        }

        model.getRules().forEach((path, rules) -> {
            if (prefix != null) {
                path = prefix + "." + path;
            }

            ModelPathBuilder pathBuilder = path(path);
            for (Rule rule : rules) {
                pathBuilder.rule(rule);
            }
        });
        return this;
    }

    /**
     * Builds the {@link Model}.
     *
     * @return a new {@link Model}.
     */
    public Model build() {
        Map<String, Iterable<Rule>> rulesMap = new LinkedHashMap<>();
        pathBuilders.forEach(pb ->
                rulesMap.put(pb.path, new ArrayList<>(pb.rules)));

        return new Model(rulesMap);
    }

    private static void validatePath(String path) {
        Objects.requireNonNull(path, "Path cannot be null");

        if (path.isEmpty()) {
            throw new IllegalArgumentException("Path cannot be empty");
        }
        if (path.startsWith(".") || path.endsWith(".")) {
            throw new IllegalArgumentException("Path cannot start or end with a dot");
        }
        if (path.contains("..")) {
            throw new IllegalArgumentException("Path cannot contain consecutive dots");
        }
    }
}
