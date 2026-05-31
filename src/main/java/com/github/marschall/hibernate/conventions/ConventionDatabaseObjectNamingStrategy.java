package com.github.marschall.hibernate.conventions;

import java.util.Map;

import org.hibernate.boot.model.naming.Identifier;
import org.hibernate.boot.model.relational.QualifiedName;
import org.hibernate.boot.model.relational.QualifiedSequenceName;
import org.hibernate.id.PersistentIdentifierGenerator;
import org.hibernate.id.enhanced.ImplicitDatabaseObjectNamingStrategy;
import org.hibernate.service.ServiceRegistry;

public final class ConventionDatabaseObjectNamingStrategy implements ImplicitDatabaseObjectNamingStrategy {

  @Override
  public QualifiedName determineSequenceName(Identifier catalogName, Identifier schemaName, Map<?, ?> configValues,
      ServiceRegistry serviceRegistry) {
    Object targetTable = configValues.get(PersistentIdentifierGenerator.TABLE);
    return new QualifiedSequenceName(catalogName, schemaName, Identifier.toIdentifier("seq_" + targetTable));
  }

  @Override
  public QualifiedName determineTableName(Identifier catalogName, Identifier schemaName, Map<?, ?> configValues,
      ServiceRegistry serviceRegistry) {
    throw new UnsupportedOperationException("determineTableName");
  }

}
