package cz.jbenak.npos.backend.tools;

import jakarta.persistence.Embeddable;
import jakarta.persistence.Entity;
import jakarta.persistence.MappedSuperclass;
import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.model.naming.PhysicalNamingStrategySnakeCaseImpl;
import org.hibernate.boot.model.relational.Namespace;
import org.hibernate.boot.model.relational.Sequence;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.dialect.PostgreSQLDialect;
import org.hibernate.mapping.*;
import org.springframework.beans.factory.annotation.AnnotatedBeanDefinition;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.boot.hibernate.SpringImplicitNamingStrategy;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.AnnotationTypeFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Generates the baseline Liquibase changelog of the whole database schema from the JPA entity model.
 * <p>
 * The schema is taken from the Hibernate mapping of all entities in {@value #ENTITY_PACKAGE}, including the audit
 * tables of Envers, exactly as Hibernate itself would create it for PostgreSQL. The entities are therefore the only
 * source of truth - tables, columns, unique constraints, check constraints, foreign keys and indexes are generated
 * only from what is declared on them. No database connection is needed.
 * </p>
 * <p>
 * Run {@link #main(String[])} from the IDE with the project root as the working directory, or from the command line:
 * </p>
 * <pre>
 * mvnw -Dmaven.test.skip=false test-compile exec:java -Dexec.classpathScope=test
 *      -Dexec.mainClass=cz.jbenak.npos.backend.tools.LiquibaseChangelogGenerator
 * </pre>
 * <p>
 * The changelog is written to {@code src/main/resources/db/changelog/0.0.0/changelog-0.0.0.xml}, or to the file
 * given as the first argument. The existing file is overwritten.
 * </p>
 * <p>
 * <strong>The generated changelog replaces the baseline</strong>, so identifiers and checksums of its change sets
 * change and every existing database has to be created again. Use the generator only while the schema can still be
 * recreated. Once a database with data which must be kept exists, changes of the model have to be delivered as
 * new incremental changelogs.
 * </p>
 * <p>
 * Notes on the generated changelog:
 * </p>
 * <ul>
 *     <li>Constraint and index names declared on entities are kept, other names follow the patterns
 *     {@code pk_<table>}, {@code uc_<table>_<columns>} and {@code fk_<table>_on_<columns>}.</li>
 *     <li>Check constraints restricting values of enum columns are not generated, so a new enum constant
 *     does not require a database change. Check constraints declared on tables are generated.</li>
 *     <li>If naming strategies or Envers settings of the application are changed, the same settings have to be
 *     applied in {@link #buildMetadata(StandardServiceRegistry)}.</li>
 * </ul>
 */
public final class LiquibaseChangelogGenerator {

    private static final String ENTITY_PACKAGE = "cz.jbenak.npos.backend.model.entities";
    private static final String VERSION = "0.0.0";
    private static final String AUTHOR = "Jan Benák";
    private static final Path DEFAULT_OUTPUT =
            Path.of("src", "main", "resources", "db", "changelog", VERSION, "changelog-" + VERSION + ".xml");

    /**
     * Audit columns of {@code AbstractAuditableEntity}, which are placed right after the primary key.
     */
    private static final List<String> AUDIT_COLUMNS = List.of("created_at", "created_by", "updated_at", "updated_by");
    private static final String AUDIT_TABLE_SUFFIX = "_aud";
    private static final List<String> REVISION_COLUMNS = List.of("rev", "revtype");

    /**
     * Maximal length of an identifier in PostgreSQL.
     */
    private static final int MAX_IDENTIFIER_LENGTH = 63;

    private static final Pattern VARCHAR = Pattern.compile("varchar\\((\\d+)\\)");
    private static final Pattern NUMERIC = Pattern.compile("numeric\\((\\d+),(\\d+)\\)");

    private final Metadata metadata;
    private final StringBuilder xml = new StringBuilder();
    private int changeSetCount;

    private LiquibaseChangelogGenerator(Metadata metadata) {
        this.metadata = metadata;
    }

    public static void main(String[] args) throws IOException {
        Path output = (args.length > 0 ? Path.of(args[0]) : DEFAULT_OUTPUT).toAbsolutePath();
        StandardServiceRegistry registry = new StandardServiceRegistryBuilder()
                .applySetting("hibernate.dialect", PostgreSQLDialect.class.getName())
                .applySetting("hibernate.boot.allow_jdbc_metadata_access", "false")
                .applySetting("hibernate.physical_naming_strategy", PhysicalNamingStrategySnakeCaseImpl.class.getName())
                .applySetting("hibernate.implicit_naming_strategy", SpringImplicitNamingStrategy.class.getName())
                .applySetting("hibernate.column_ordering_strategy", "legacy")
                .build();
        try {
            LiquibaseChangelogGenerator generator = new LiquibaseChangelogGenerator(buildMetadata(registry));
            String changelog = generator.generate();
            Files.createDirectories(output.getParent());
            Files.writeString(output, changelog, StandardCharsets.UTF_8);
            System.out.printf("Changelog with %d change sets written to %s%n", generator.changeSetCount, output);
        } finally {
            StandardServiceRegistryBuilder.destroy(registry);
        }
    }

    private static Metadata buildMetadata(StandardServiceRegistry registry) {
        ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(false) {
            @Override
            protected boolean isCandidateComponent(AnnotatedBeanDefinition beanDefinition) {
                // abstract mapped superclasses are wanted as well
                return beanDefinition.getMetadata().isIndependent();
            }
        };
        scanner.addIncludeFilter(new AnnotationTypeFilter(Entity.class));
        scanner.addIncludeFilter(new AnnotationTypeFilter(Embeddable.class));
        scanner.addIncludeFilter(new AnnotationTypeFilter(MappedSuperclass.class));
        MetadataSources sources = new MetadataSources(registry);
        scanner.findCandidateComponents(ENTITY_PACKAGE).stream()
                .map(BeanDefinition::getBeanClassName)
                .sorted()
                .forEach(sources::addAnnotatedClassName);
        return sources.buildMetadata();
    }

    private String generate() {
        List<Table> tables = new ArrayList<>();
        List<Sequence> sequences = new ArrayList<>();
        for (Namespace namespace : metadata.getDatabase().getNamespaces()) {
            namespace.getTables().stream().filter(Table::isPhysicalTable).forEach(tables::add);
            namespace.getSequences().forEach(sequences::add);
        }
        tables.sort(Comparator.comparing(Table::getName));
        sequences.sort(Comparator.comparing(LiquibaseChangelogGenerator::sequenceName));

        xml.append("""
                <?xml version="1.0" encoding="UTF-8"?>
                <!--
                    Generated from the JPA entity model by %s.
                    Do not edit this file manually, change the entities and generate it again.
                -->
                <databaseChangeLog
                        xmlns="http://www.liquibase.org/xml/ns/dbchangelog"
                        xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
                        xsi:schemaLocation="http://www.liquibase.org/xml/ns/dbchangelog
                                      http://www.liquibase.org/xml/ns/dbchangelog/dbchangelog-5.0.xsd"
                        objectQuotingStrategy="QUOTE_ONLY_RESERVED_WORDS">
                """.formatted(LiquibaseChangelogGenerator.class.getName()));
        sequences.forEach(this::appendSequence);
        tables.forEach(this::appendTable);
        tables.forEach(this::appendUniqueConstraints);
        tables.forEach(this::appendCheckConstraints);
        tables.forEach(this::appendForeignKeys);
        tables.forEach(this::appendIndexes);
        xml.append("\n</databaseChangeLog>\n");
        return xml.toString();
    }

    private void appendSequence(Sequence sequence) {
        openChangeSet();
        xml.append("        <createSequence incrementBy=\"").append(sequence.getIncrementSize())
                .append("\" sequenceName=\"").append(sequenceName(sequence))
                .append("\" startValue=\"").append(sequence.getInitialValue()).append("\"/>\n");
        closeChangeSet();
    }

    private void appendTable(Table table) {
        List<String> primaryKey = primaryKeyColumns(table);
        openChangeSet();
        xml.append("        <createTable tableName=\"").append(table.getName()).append("\">\n");
        for (Column column : orderedColumns(table, primaryKey)) {
            boolean inPrimaryKey = primaryKey.contains(column.getName());
            xml.append("            <column name=\"").append(column.getName())
                    .append("\" type=\"").append(liquibaseType(column.getSqlType(metadata))).append("\"");
            if (inPrimaryKey || !column.isNullable()) {
                xml.append(">\n                <constraints nullable=\"false\"");
                if (inPrimaryKey) {
                    xml.append(" primaryKey=\"true\" primaryKeyName=\"")
                            .append(identifier("pk_" + table.getName())).append("\"");
                }
                xml.append("/>\n            </column>\n");
            } else {
                xml.append("/>\n");
            }
        }
        xml.append("        </createTable>\n");
        closeChangeSet();
    }

    /**
     * Columns in the order used in the changelog - primary key, audit columns and the other columns for entity
     * tables; revision number, revision type, rest of the primary key and the other columns for audit tables.
     */
    private static List<Column> orderedColumns(Table table, List<String> primaryKey) {
        List<String> leading = new ArrayList<>();
        if (table.getName().endsWith(AUDIT_TABLE_SUFFIX)) {
            leading.addAll(REVISION_COLUMNS);
            leading.addAll(primaryKey);
        } else {
            leading.addAll(primaryKey);
            leading.addAll(AUDIT_COLUMNS);
        }
        List<Column> ordered = new ArrayList<>();
        for (String name : leading) {
            table.getColumns().stream()
                    .filter(column -> column.getName().equals(name) && !ordered.contains(column))
                    .forEach(ordered::add);
        }
        table.getColumns().stream().filter(column -> !ordered.contains(column)).forEach(ordered::add);
        return ordered;
    }

    private void appendUniqueConstraints(Table table) {
        Set<String> primaryKey = new HashSet<>(primaryKeyColumns(table));
        // the same columns can be declared unique in more ways (unique column, natural id, one-to-one, @UniqueConstraint)
        Map<Set<String>, UniqueConstraint> constraints = new LinkedHashMap<>();
        for (UniqueKey uniqueKey : table.getUniqueKeys().values()) {
            List<String> columns = uniqueKey.getColumns().stream().map(Column::getName).toList();
            String declaredName = uniqueKey.isNameExplicit() ? uniqueKey.getName() : null;
            constraints.merge(new HashSet<>(columns), new UniqueConstraint(declaredName, columns),
                    (first, second) -> first.name() != null ? first : second);
        }
        for (Column column : table.getColumns()) {
            if (column.isUnique()) {
                constraints.putIfAbsent(Set.of(column.getName()), new UniqueConstraint(null, List.of(column.getName())));
            }
        }
        constraints.values().stream()
                .filter(constraint -> !new HashSet<>(constraint.columns()).equals(primaryKey))
                .sorted(Comparator.comparing(constraint -> String.join(",", constraint.columns())))
                .forEach(constraint -> {
                    String name = constraint.name() != null ? constraint.name()
                            : identifier("uc_" + table.getName() + "_" + String.join("_", constraint.columns()));
                    openChangeSet();
                    xml.append("        <addUniqueConstraint columnNames=\"").append(String.join(", ", constraint.columns()))
                            .append("\" constraintName=\"").append(name)
                            .append("\"\n                             tableName=\"").append(table.getName()).append("\"/>\n");
                    closeChangeSet();
                });
    }

    private void appendCheckConstraints(Table table) {
        int unnamed = 0;
        for (CheckConstraint check : table.getChecks()) {
            String name = check.getName() != null && !check.getName().isBlank() ? check.getName()
                    : identifier("ck_" + table.getName() + "_" + ++unnamed);
            openChangeSet();
            xml.append("        <sql>ALTER TABLE ").append(table.getName()).append(" ADD CONSTRAINT ").append(name)
                    .append(" CHECK (").append(escape(check.getConstraint())).append(")</sql>\n");
            closeChangeSet();
        }
    }

    private void appendForeignKeys(Table table) {
        Set<String> names = new HashSet<>();
        table.getForeignKeyCollection().stream()
                .filter(foreignKey -> foreignKey.isCreationEnabled() && foreignKey.isPhysicalConstraint())
                .sorted(Comparator.comparing(foreignKey -> columnNames(foreignKey.getColumns(), ",")))
                .forEach(foreignKey -> {
                    Table referencedTable = foreignKey.getReferencedTable();
                    List<Column> referencedColumns = foreignKey.isReferenceToPrimaryKey()
                            ? referencedTable.getPrimaryKey().getColumns()
                            : foreignKey.getReferencedColumns();
                    String name = identifier("fk_" + table.getName() + "_on_" + columnNames(foreignKey.getColumns(), "_"));
                    if (!names.add(name)) {
                        throw new IllegalStateException("Foreign key name " + name + " is not unique");
                    }
                    openChangeSet();
                    xml.append("        <addForeignKeyConstraint baseColumnNames=\"").append(columnNames(foreignKey.getColumns(), ", "))
                            .append("\" baseTableName=\"").append(table.getName())
                            .append("\"\n                                 constraintName=\"").append(name)
                            .append("\" referencedColumnNames=\"").append(columnNames(referencedColumns, ", "))
                            .append("\"\n                                 referencedTableName=\"").append(referencedTable.getName()).append("\"/>\n");
                    closeChangeSet();
                });
    }

    private void appendIndexes(Table table) {
        table.getIndexes().values().stream()
                .sorted(Comparator.comparing(Index::getName))
                .forEach(index -> {
                    openChangeSet();
                    xml.append("        <createIndex indexName=\"").append(index.getName())
                            .append("\" tableName=\"").append(table.getName()).append("\">\n");
                    for (Selectable selectable : index.getSelectables()) {
                        xml.append("            <column name=\"").append(((Column) selectable).getName()).append("\"/>\n");
                    }
                    xml.append("        </createIndex>\n");
                    closeChangeSet();
                });
    }

    private void openChangeSet() {
        xml.append("    <changeSet id=\"").append(VERSION).append('-').append(++changeSetCount)
                .append("\" author=\"").append(AUTHOR).append("\">\n");
    }

    private void closeChangeSet() {
        xml.append("    </changeSet>\n");
    }

    private static List<String> primaryKeyColumns(Table table) {
        return table.getPrimaryKey() == null ? List.of()
                : table.getPrimaryKey().getColumns().stream().map(Column::getName).toList();
    }

    private static String columnNames(List<Column> columns, String delimiter) {
        return String.join(delimiter, columns.stream().map(Column::getName).toList());
    }

    private static String sequenceName(Sequence sequence) {
        return sequence.getName().getSequenceName().getText();
    }

    /**
     * Shortens a generated name to the length PostgreSQL accepts, keeping it unique by a hash of the whole name.
     */
    private static String identifier(String name) {
        if (name.length() <= MAX_IDENTIFIER_LENGTH) {
            return name;
        }
        String hash = String.format("%08x", name.hashCode());
        return name.substring(0, MAX_IDENTIFIER_LENGTH - hash.length() - 1) + "_" + hash;
    }

    /**
     * Converts a column type of the PostgreSQL dialect of Hibernate to the type notation used in the changelog.
     */
    private static String liquibaseType(String sqlType) {
        String type = sqlType.toLowerCase(Locale.ROOT).trim();
        Matcher matcher;
        return switch (type) {
            case "uuid" -> "UUID";
            case "boolean" -> "BOOLEAN";
            case "integer" -> "INT";
            case "bigint" -> "BIGINT";
            case "smallint" -> "SMALLINT";
            case "date" -> "DATE";
            case "oid" -> "oid";
            case "timestamp(6)" -> "DATETIME";
            case "timestamp(6) with time zone" -> "TIMESTAMP WITH TIME ZONE";
            default -> {
                if ((matcher = VARCHAR.matcher(type)).matches()) {
                    yield "VARCHAR(" + matcher.group(1) + ")";
                }
                if ((matcher = NUMERIC.matcher(type)).matches()) {
                    yield "DECIMAL(" + matcher.group(1) + ", " + matcher.group(2) + ")";
                }
                throw new IllegalStateException("Column type '" + sqlType + "' has no mapping to a changelog type, "
                        + "add it to LiquibaseChangelogGenerator.liquibaseType");
            }
        };
    }

    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private record UniqueConstraint(String name, List<String> columns) {
    }
}
