package CO3.analysis;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * CO3 Annex C.3: Annotation + reflection test turning an architectural rule
 * into an automated check rather than a forgotten comment.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface DesignRule {
    String layer();
    boolean allowPublicSetters() default false;
    String axis();
}
