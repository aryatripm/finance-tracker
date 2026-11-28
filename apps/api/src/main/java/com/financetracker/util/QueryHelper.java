package com.financetracker.util;

import jakarta.persistence.criteria.*;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class QueryHelper<T> {

    private static final Set<String> VALID_OPERATORS =
            Set.of("eq", "ne", "gt", "ge", "lt", "le", "lk");

    /**
     * Build a JPA Specification based on filter and sort strings.
     *
     * @param filter A string representing filter conditions in the format "field1 operator1 value1 and field2 operator2 value2 ...".
     *               Supported operators: eq, ne, gt, ge, lt, le, lk (like).
     *               Multiple conditions can be combined with "and".
     * @param sort   A string representing sort conditions in the format "field direction".
     *               Direction can be "asc" or "desc". Multiple sorts can be separated by commas.
     * @return A Specification object that can be used in JPA queries.
     * @throws IllegalArgumentException if the filter or sort format is invalid.
     */
    public Specification<T> buildSpecification2(String filter, String sort) throws IllegalArgumentException {
        return (root, query, criteriaBuilder) -> {

            List<Predicate> predicates = new ArrayList<>();
            List<Order> orders = new ArrayList<>();

            if (!filter.isBlank()) {
                String[] parts = filter.split(" ");

                int countFilter = parts.length / 3;

                if (countFilter == 0 || parts.length % 4 != 3) {
                    throw new IllegalArgumentException("Invalid filter format: " + filter);
                }

                for (int i = 0; i < countFilter; i++) {
                    String field = parts[i * 4];
                    String operator = parts[i * 4 + 1];
                    String value = parts[i * 4 + 2];

                    Predicate predicate = switch (operator.toLowerCase()) {
                        case "eq" -> criteriaBuilder.equal(criteriaBuilder.lower(root.get(field)), value.toLowerCase());
                        case "ne" ->
                                criteriaBuilder.notEqual(criteriaBuilder.lower(root.get(field)), value.toLowerCase());
                        case "gt" ->
                                criteriaBuilder.greaterThan(criteriaBuilder.lower(root.get(field)), value.toLowerCase());
                        case "ge" ->
                                criteriaBuilder.greaterThanOrEqualTo(criteriaBuilder.lower(root.get(field)), value.toLowerCase());
                        case "lt" ->
                                criteriaBuilder.lessThan(criteriaBuilder.lower(root.get(field)), value.toLowerCase());
                        case "le" ->
                                criteriaBuilder.lessThanOrEqualTo(criteriaBuilder.lower(root.get(field)), value.toLowerCase());
                        case "lk" ->
                                criteriaBuilder.like(criteriaBuilder.lower(root.get(field)), "%" + value.toLowerCase() + "%");
                        default -> throw new IllegalArgumentException("Unsupported operator: " + operator);
                    };

                    predicates.add(predicate);
                }
            }

            if (!sort.isBlank()) {
                try {
                    String[] sortParts = sort.split(",");

                    for (String sortPart : sortParts) {
                        String[] sortElements = sortPart.trim().split(" ");
                        String field = sortElements[0];
                        String direction = sortElements.length > 1 ? sortElements[1].toLowerCase() : "asc";
                        if (direction.equals("asc")) {
                            orders.add(criteriaBuilder.asc(root.get(field)));
                        } else if (direction.equals("desc")) {
                            orders.add(criteriaBuilder.desc(root.get(field)));
                        } else {
                            throw new IllegalArgumentException("Invalid sort direction: " + direction);
                        }
                    }
                } catch (Exception e) {
                    throw new IllegalArgumentException("Invalid filter format: " + sort);
                }
            }

            return query != null ? query.where(predicates.toArray(new Predicate[0])).orderBy(orders).getRestriction() : null;
        };
    }

    public Sort buildSort(String sort) {
        List<Sort.Order> orders = new ArrayList<>();

        if (sort != null && !sort.isBlank()) {
            try {
                String[] sortParts = sort.split(",");

                for (String sortPart : sortParts) {
                    String[] sortElements = sortPart.trim().split(" ");
                    String fieldPath = sortElements[0].trim();
                    String direction = sortElements.length > 1 ? sortElements[1].toLowerCase() : "asc";

                    // Validasi direction
                    if (!direction.equals("asc") && !direction.equals("desc")) {
                        throw new IllegalArgumentException("Invalid sort direction: " + direction);
                    }

                    Sort.Order order = new Sort.Order(
                            direction.equals("asc") ? Sort.Direction.ASC : Sort.Direction.DESC,
                            fieldPath
                    );

                    order = order.ignoreCase();

                    orders.add(order);
                }

            } catch (Exception e) {
                throw new IllegalArgumentException("Invalid sort format: " + sort);
            }
        }

        return orders.isEmpty() ? Sort.unsorted() : Sort.by(orders);
    }

    /**
     * Build a JPA Specification based on filter and sort strings with support for nested fields and logical operators.
     *
     * @param filter A string representing filter conditions in the format "field1 operator1 value1 [and|or] field2 operator2 value2 ...".
     *               Supported operators: eq, ne, gt, ge, lt, le, lk (like).
     *               Multiple conditions can be combined with "and" or "or".
     * @param sort   A string representing sort conditions in the format "field direction".
     *               Direction can be "asc" or "desc". Multiple sorts can be separated by commas.
     * @return A Specification object that can be used in JPA queries.
     * @throws IllegalArgumentException if the filter or sort format is invalid.
     */
    public Specification<T> buildSpecification(String filter, String sort) throws IllegalArgumentException {
        return (root, query, cb) -> {
            List<Order> orders = new ArrayList<>();
            Map<String, Join<?, ?>> joins = new HashMap<>();
            Predicate finalPredicate = null;

            // ====== FILTER HANDLING ======
            if (filter != null && !filter.isBlank()) {
                List<String> tokens = tokenize(filter);
                List<Object> elements = new ArrayList<>();

                int i = 0;
                while (i < tokens.size()) {
                    if (i + 2 >= tokens.size()) {
                        throw new IllegalArgumentException("Invalid filter format near: " + tokens.get(i));
                    }

                    String fieldPath = tokens.get(i);
                    String operator = tokens.get(i + 1).toLowerCase();
                    String value = tokens.get(i + 2);

                    if (!VALID_OPERATORS.contains(operator)) {
                        throw new IllegalArgumentException("Unsupported operator: " + operator);
                    }

                    Path<?> path = getPath(root, joins, fieldPath);
                    Predicate predicate = buildPredicate(cb, path, operator, value);
                    elements.add(predicate);

                    i += 3;

                    if (i < tokens.size()) {
                        String logical = tokens.get(i).toLowerCase();
                        if (logical.equals("and") || logical.equals("or")) {
                            elements.add(logical);
                            i++;
                        } else {
                            throw new IllegalArgumentException("Expected 'and' or 'or' but found: " + logical);
                        }
                    }
                }

                finalPredicate = buildLogicalPredicate(cb, elements);
            }

            // ====== SORT HANDLING ======
            if (sort != null && !sort.isBlank()) {
                String[] sortParts = sort.split(",");
                for (String sortPart : sortParts) {
                    String[] sortElements = sortPart.trim().split(" ");
                    String fieldPath = sortElements[0];
                    String direction = sortElements.length > 1 ? sortElements[1].toLowerCase() : "asc";

                    Path<?> path = getPath(root, joins, fieldPath);

                    if (direction.equals("asc")) {
                        orders.add(cb.asc(path));
                    } else if (direction.equals("desc")) {
                        orders.add(cb.desc(path));
                    } else {
                        throw new IllegalArgumentException("Invalid sort direction: " + direction);
                    }
                }
            }

            if (!orders.isEmpty() && query != null) {
                query.orderBy(orders);
            }

            //query.distinct(true);

            return finalPredicate != null ? finalPredicate : cb.conjunction();
        };
    }

    private Path<?> getPath(Root<?> root, Map<String, Join<?, ?>> joins, String fieldPath) {
        if (!fieldPath.contains(".")) {
            return root.get(fieldPath);
        }

        String[] parts = fieldPath.split("\\.");
        From<?, ?> path = root;
        StringBuilder currentPath = new StringBuilder();

        for (int i = 0; i < parts.length - 1; i++) {
            String joinField = parts[i];
            if (i > 0) {
                currentPath.append(".");
            }
            currentPath.append(joinField);
            String joinKey = currentPath.toString();

            From<?, ?> currentFrom = path;
            joins.computeIfAbsent(joinKey, k -> currentFrom.join(joinField, JoinType.LEFT));
            path = joins.get(joinKey);
        }

        return path.get(parts[parts.length - 1]);
    }

    private Predicate buildPredicate(CriteriaBuilder cb, Path<?> path, String operator, String rawValue) {
        // treat literal "null" (case-insensitive) as null-check request
        boolean valueIsNullLiteral = rawValue == null || "null".equalsIgnoreCase(rawValue);

        Class<?> type = path.getJavaType();

        // ---------- STRING ----------
        if (String.class.equals(type)) {
            // If user explicitly asked 'field eq null' or 'ne null'
            if (valueIsNullLiteral) {
                if ("eq".equals(operator)) return cb.isNull(path);
                if ("ne".equals(operator)) return cb.isNotNull(path);
                throw new IllegalArgumentException("Operator " + operator + " tidak cocok untuk null pada String");
            }

            String value = rawValue.toLowerCase();
            // use coalesce so LOWER won't receive NULL
            Expression<String> expr = cb.lower(cb.coalesce(path.as(String.class), cb.literal("")));
            return switch (operator) {
                case "eq" -> cb.equal(expr, value);
                case "ne" -> cb.notEqual(expr, value);
                case "lk" -> cb.like(expr, "%" + value + "%");
                default -> throw new IllegalArgumentException("Operator " + operator + " tidak cocok untuk String");
            };
        }

        // ---------- UUID ----------
        if (UUID.class.equals(type)) {
            if (valueIsNullLiteral) {
                if ("eq".equals(operator)) return cb.isNull(path);
                if ("ne".equals(operator)) return cb.isNotNull(path);
                throw new IllegalArgumentException("Operator " + operator + " tidak cocok untuk null pada UUID");
            }

            if ("lk".equals(operator)) {
                Expression<String> expr = cb.lower(cb.coalesce(path.as(String.class), cb.literal("")));
                return cb.like(expr, "%" + rawValue.toLowerCase() + "%");
            }

            try {
                UUID uuidVal = UUID.fromString(rawValue);
                Expression<UUID> expr = path.as(UUID.class);
                return switch (operator) {
                    case "eq" -> cb.and(cb.isNotNull(path), cb.equal(expr, uuidVal));
                    case "ne" -> cb.and(cb.isNotNull(path), cb.notEqual(expr, uuidVal));
                    default -> throw new IllegalArgumentException("Operator " + operator + " tidak cocok untuk UUID");
                };
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Format UUID tidak valid: " + rawValue);
            }
        }

        // ---------- BOOLEAN ----------
        if (Boolean.class.equals(type) || boolean.class.equals(type)) {
            if (valueIsNullLiteral) {
                if ("eq".equals(operator)) return cb.isNull(path);
                if ("ne".equals(operator)) return cb.isNotNull(path);
                throw new IllegalArgumentException("Operator " + operator + " tidak cocok untuk null pada Boolean");
            }

            boolean boolVal = Boolean.parseBoolean(rawValue);
            Expression<Boolean> expr = path.as(Boolean.class);
            return switch (operator) {
                case "eq" -> cb.and(cb.isNotNull(path), cb.equal(expr, boolVal));
                case "ne" -> cb.and(cb.isNotNull(path), cb.notEqual(expr, boolVal));
                default -> throw new IllegalArgumentException("Operator " + operator + " tidak cocok untuk Boolean");
            };
        }

        // ---------- NUMERIC ----------
        if (Number.class.isAssignableFrom(type) || (type.isPrimitive() && type != boolean.class)) {
            if (valueIsNullLiteral) {
                if ("eq".equals(operator)) return cb.isNull(path);
                if ("ne".equals(operator)) return cb.isNotNull(path);
                throw new IllegalArgumentException("Operator " + operator + " tidak cocok untuk null pada Number");
            }

            Number numVal = parseNumber(rawValue, type);
            Expression<? extends Number> expr = path.as((Class<? extends Number>) type);

            // ensure we don't compare nulls for ordering comparisons by adding isNotNull
            return switch (operator) {
                case "eq" -> cb.and(cb.isNotNull(path), cb.equal(expr, numVal));
                case "ne" -> cb.and(cb.isNotNull(path), cb.notEqual(expr, numVal));
                case "gt" -> cb.and(cb.isNotNull(path), cb.gt(expr, numVal));
                case "ge" -> cb.and(cb.isNotNull(path), cb.ge(expr, numVal));
                case "lt" -> cb.and(cb.isNotNull(path), cb.lt(expr, numVal));
                case "le" -> cb.and(cb.isNotNull(path), cb.le(expr, numVal));
                default -> throw new IllegalArgumentException("Operator " + operator + " tidak cocok untuk angka");
            };
        }

        // ---------- ENUM ----------
        if (type.isEnum()) {
            if (valueIsNullLiteral) {
                if ("eq".equals(operator)) return cb.isNull(path);
                if ("ne".equals(operator)) return cb.isNotNull(path);
                throw new IllegalArgumentException("Operator " + operator + " tidak cocok untuk null pada Enum");
            }

            Class<? extends Enum<?>> enumType = (Class<? extends Enum<?>>) type;
            Enum<?> enumVal = parseEnumValue(rawValue, enumType);
//            Expression<? extends Enum<?>> expr = path.as((Class<? extends Enum<?>>) enumType);
            Expression<String> exprStr = cb.lower(path.as(String.class));
            String valueLower = rawValue.toLowerCase();

            return switch (operator) {
                case "eq" -> cb.and(cb.isNotNull(path), cb.equal(path, enumVal));
                case "ne" -> cb.and(cb.isNotNull(path), cb.notEqual(path, enumVal));
                case "lk" -> cb.and(cb.isNotNull(path), cb.like(exprStr, "%" + valueLower + "%"));
                default -> throw new IllegalArgumentException("Operator " + operator + " tidak cocok untuk Enum");
            };
        }

        // ---------- DATE / TIME ----------
        if (Date.class.isAssignableFrom(type) || LocalDate.class.isAssignableFrom(type) || LocalDateTime.class.isAssignableFrom(type)) {
            if (valueIsNullLiteral) {
                if ("eq".equals(operator)) return cb.isNull(path);
                if ("ne".equals(operator)) return cb.isNotNull(path);
                throw new IllegalArgumentException("Operator " + operator + " tidak cocok untuk null pada Date/Time");
            }

            try {
                if (LocalDate.class.isAssignableFrom(type)) {
                    LocalDate compVal = LocalDate.parse(rawValue);
                    Expression<LocalDate> expr = path.as(LocalDate.class);

                    return switch (operator) {
                        case "eq" -> cb.and(cb.isNotNull(path), cb.equal(expr, compVal));
                        case "ne" -> cb.and(cb.isNotNull(path), cb.notEqual(expr, compVal));
                        case "gt" -> cb.and(cb.isNotNull(path), cb.greaterThan(expr, compVal));
                        case "ge" -> cb.and(cb.isNotNull(path), cb.greaterThanOrEqualTo(expr, compVal));
                        case "lt" -> cb.and(cb.isNotNull(path), cb.lessThan(expr, compVal));
                        case "le" -> cb.and(cb.isNotNull(path), cb.lessThanOrEqualTo(expr, compVal));
                        default ->
                                throw new IllegalArgumentException("Operator " + operator + " tidak cocok untuk tipe " + type.getSimpleName());
                    };
                } else if (LocalDateTime.class.isAssignableFrom(type)) {
                    LocalDateTime compVal = LocalDateTime.parse(rawValue);
                    Expression<LocalDateTime> expr = path.as(LocalDateTime.class);

                    return switch (operator) {
                        case "eq" -> cb.and(cb.isNotNull(path), cb.equal(expr, compVal));
                        case "ne" -> cb.and(cb.isNotNull(path), cb.notEqual(expr, compVal));
                        case "gt" -> cb.and(cb.isNotNull(path), cb.greaterThan(expr, compVal));
                        case "ge" -> cb.and(cb.isNotNull(path), cb.greaterThanOrEqualTo(expr, compVal));
                        case "lt" -> cb.and(cb.isNotNull(path), cb.lessThan(expr, compVal));
                        case "le" -> cb.and(cb.isNotNull(path), cb.lessThanOrEqualTo(expr, compVal));
                        default ->
                                throw new IllegalArgumentException("Operator " + operator + " tidak cocok untuk tipe " + type.getSimpleName());
                    };
                } else {
                    Date compVal = parseDate(rawValue, type);
                    Expression<Date> expr = path.as(Date.class);

                    return switch (operator) {
                        case "eq" -> cb.and(cb.isNotNull(path), cb.equal(expr, compVal));
                        case "ne" -> cb.and(cb.isNotNull(path), cb.notEqual(expr, compVal));
                        case "gt" -> cb.and(cb.isNotNull(path), cb.greaterThan(expr, compVal));
                        case "ge" -> cb.and(cb.isNotNull(path), cb.greaterThanOrEqualTo(expr, compVal));
                        case "lt" -> cb.and(cb.isNotNull(path), cb.lessThan(expr, compVal));
                        case "le" -> cb.and(cb.isNotNull(path), cb.lessThanOrEqualTo(expr, compVal));
                        default ->
                                throw new IllegalArgumentException("Operator " + operator + " tidak cocok untuk tipe " + type.getSimpleName());
                    };
                }
            } catch (IllegalArgumentException e) {
                throw e;
            } catch (Exception e) {
                throw new IllegalArgumentException("Error processing Date/Time type: " + e.getMessage());
            }
        }

        throw new IllegalArgumentException("Tipe data tidak didukung: " + type.getSimpleName());
    }

    // helper to parse enum value (by name case-insensitive or by ordinal)
    private Enum<?> parseEnumValue(String value, Class<? extends Enum<?>> enumType) {
        if (value == null) return null;

        Object[] constants = enumType.getEnumConstants();
        if (constants == null || constants.length == 0) {
            throw new IllegalArgumentException("Tipe enum tidak valid: " + enumType.getSimpleName());
        }

        // try by name (case-insensitive)
        for (Object c : constants) {
            Enum<?> e = (Enum<?>) c;
            if (e.name().equalsIgnoreCase(value)) {
                return e;
            }
        }

        // try by ordinal if numeric
        try {
            int ord = Integer.parseInt(value);
            if (ord >= 0 && ord < constants.length) return (Enum<?>) constants[ord];
        } catch (NumberFormatException ignored) {
            // not an ordinal
        }

        throw new IllegalArgumentException("Nilai enum tidak valid untuk " + enumType.getSimpleName() + ": " + value);
    }

    private Predicate buildLogicalPredicate(CriteriaBuilder cb, List<Object> elements) {
        if (elements.isEmpty()) return cb.conjunction();
        if (elements.size() == 1 && elements.get(0) instanceof Predicate p) return p;

        Predicate current = (Predicate) elements.get(0);

        for (int i = 1; i < elements.size(); i += 2) {
            String logical = (String) elements.get(i);
            Predicate next = (Predicate) elements.get(i + 1);

            if (logical.equals("and")) {
                current = cb.and(current, next);
            } else if (logical.equals("or")) {
                current = cb.or(current, next);
            }
        }

        return current;
    }

    private Number parseNumber(String value, Class<?> type) {
        try {
            if (type.equals(Integer.class) || type.equals(int.class)) return Integer.valueOf(value);
            if (type.equals(Long.class) || type.equals(long.class)) return Long.valueOf(value);
            if (type.equals(Double.class) || type.equals(double.class)) return Double.valueOf(value);
            if (type.equals(Float.class) || type.equals(float.class)) return Float.valueOf(value);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Format angka tidak valid untuk tipe " + type.getSimpleName() + ": " + value);
        }
        throw new IllegalArgumentException("Tipe numerik tidak didukung: " + type.getSimpleName());
    }

    private Date parseDate(String value, Class<?> type) {
        if (Date.class.isAssignableFrom(type)) {
            String[] patterns = {"yyyy-MM-dd'T'HH:mm:ss", "yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd"};
            for (String pattern : patterns) {
                try {
                    return new SimpleDateFormat(pattern).parse(value);
                } catch (ParseException ignored) {
                }
            }
            throw new IllegalArgumentException("Format tanggal tidak valid (gunakan yyyy-MM-dd atau yyyy-MM-dd HH:mm:ss): " + value);
        }
        throw new IllegalArgumentException("Tipe tanggal tidak didukung: " + type.getSimpleName());
    }

    private List<String> tokenize(String input) {
        Pattern pattern = Pattern.compile("\"([^\"]*)\"|(\\S+)");
        Matcher matcher = pattern.matcher(input);
        List<String> tokens = new ArrayList<>();

        while (matcher.find()) {
            tokens.add(matcher.group(1) != null ? matcher.group(1) : matcher.group(2));
        }
        return tokens;
    }
}
