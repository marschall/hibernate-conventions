package com.github.marschall.hibernate.conventions;

import org.hibernate.boot.model.naming.Identifier;
import org.hibernate.boot.model.naming.PhysicalNamingStrategyStandardImpl;
import org.hibernate.engine.jdbc.env.spi.JdbcEnvironment;

public final class ConventionPhysicalNamingStrategy extends PhysicalNamingStrategyStandardImpl {

  @Override
  public Identifier toPhysicalTableName(Identifier logicalName, JdbcEnvironment context) {
    return Identifier.toIdentifier("t_" + logicalName.getText());
  }

  @Override
  public Identifier toPhysicalSequenceName(Identifier logicalName, JdbcEnvironment context) {
    return Identifier.toIdentifier("seq_" + logicalName.getText());
  }

}
