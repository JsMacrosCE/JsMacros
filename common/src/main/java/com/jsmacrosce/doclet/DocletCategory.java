package com.jsmacrosce.doclet;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@DocletIgnore
@Documented
@Retention(RetentionPolicy.SOURCE)
@Target(ElementType.TYPE)
public @interface DocletCategory {
    /**
     * Groups entries in reference indexes and the sidebar. Separate nested categories
     * with slashes, as in {@code "Entities/Animals"}.
     */
    String value();
}
