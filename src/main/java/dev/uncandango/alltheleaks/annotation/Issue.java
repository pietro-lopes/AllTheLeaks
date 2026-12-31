package dev.uncandango.alltheleaks.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

//? if <=1.20.1 {
/*@SuppressWarnings("UnusedReturnValue")
*///?}
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Issue {
	String modId();

	String issueId() default "[untracked]";

	/** A range like "[1.0.0,2.0.0)" or "[1.0.0]", or "*" for all versions. Without brackets, any version would match */
	String versionRange();

	String[] mixins() default {};

	boolean solved() default false;

	String[] extraModDep() default {};

	String[] extraModDepVersions() default {};

	String config() default "";

	boolean devOnly() default false;

	String[] mixinsToCancel() default {};

	boolean configActivated() default false;

	String onlyIfModAbsent() default "";

	String description() default "";

	/** The mod releases it by itself after a while, it is cleared with {@code LeakCheck} when a command checks for leaks */
	boolean onLeakCheck() default false;

	/** Fields that hold what leaks, like {@code com.example.Class#field}. Only those that generateFixes does not find itself */
	String[] suspects() default {};

	/**
	 * For a fix that releases fields of other mods too: the id of a mod or the name of a class that is always in the
	 * trace of the suspect. The fields can also leak for another reason, which the fix does not help with
	 */
	String through() default "";
}
