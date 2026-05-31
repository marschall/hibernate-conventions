package com.github.marschall.hibernate.conventions;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import org.hibernate.annotations.Type;


@Type(AvroType.class)
@Retention(RUNTIME)
@Target({FIELD, METHOD})
public @interface AvroValue {

}
