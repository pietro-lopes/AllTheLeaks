# All The Leaks

See `README.md` for the build, the source folders and the dev runs.

## Rules

### Prove that it exists before using it

This is a hard rule for everything in the `leaks` package, there are no exceptions.

Every class, method and field of another mod must be looked up when the issue is loaded, in the static block of its
class, **also when the code calls it directly**. Mods rename things and change signatures. With the proof, that only
skips the issue with a message in the log. Without it, the game crashes later, for example in the middle of a level tick.

```java
static {
    // runtime integrity check
    ReflectionHelper.getMethodFromClass(WrapperWorld.class, "onIVWorldTickPre",
            MethodType.methodType(void.class, LevelTickEvent.Pre.class), false);
    ReflectionHelper.getFieldFromClass(BaseModule.class, "allModules", List.class, true);
    ReflectionHelper.getClass("com.example.OnlyUsedWithInstanceof");
}
```

- Use the exact types of the declaration, the lookup compares the return type and the parameters.
- What only exists with an optional mod is looked up inside `if (ModList.get().isLoaded("modid"))`, so that the issue still
  works without that mod.
- Methods that a mod inherits from Minecraft are left out. On 1.20.1 they have other names in the released jar.
- When the proof fails, the class can't be used at all. A mixin that calls it needs `catch (LinkageError ignored)` and
  has to leave the mod as it is without us. An issue that uses another issue loads that class in its own static block.
- What an issue registers with `LeakCheck.before` follows the same rule: the code stays in the class of the issue, and it is
  registered in the constructor, so that it never exists when the proof fails.

`./gradlew :<version>:checkLeakIntegrity` checks this, and the jar is not built when it fails. Never weaken the check or
add an exception to make it pass, add the missing proof. It can't see the `catch` of the mixins, check those yourself.
