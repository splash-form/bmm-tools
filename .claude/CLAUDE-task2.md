# Objective

Convert the style of kotlin classes in package ./bmmModel/src/main/kotlin/elModel such that properties declared in the constructor are moved to being class properties, along with the block comment. Example:

Before
------
```
abstract class ElPredicate(
    /**
     * The value generator being tested.
     */
    val operand: ElValueGenerator
) : ElSimple() {
```

After
-----

```
abstract class ElPredicate(operand: ElValueGenerator): ElSimple() {

    /**
     * The value generator being tested.
     */
    val operand: ElValueGenerator = operand

```

# File locations

The files to be updated are in ./bmmModel/src/main/kotlin/elModel and sub-directories.



