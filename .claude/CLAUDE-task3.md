# Objective

Within the bmmModel module of this project, create visitor support classes for traversing a BmmClass or BmmEnumerator instance structure with a visitor object.

Create similar classes for ElExpression.

# Detailed Requirement

## BmmClassVisitor

The abstract class BmmClassVisitor contains routines like the following, for every property of a BmmClass, recursively:

```
enterBmmClass (class: BmmClass) {}
exitBmmClass (class: BmmClass) {}

enterBmmProperty (class: BmmProperty) {}
exitBmmProperty (class: BmmProperty) {}

enterBmmFunction (class: BmmFunction) {}
exitBmmFunction (class: BmmFunction) {}
 
// etc
```

However, it should not enter any ElExpression or related structure. That will be done by a secondary visitor for ElExpressions. See below. The BmmClassIterator should instantiate ElExpressionIterator whenever it hits an ElExpression, or any specialisation or subpart of ElExpression. The ElExpressionIterator should then traverse the expression structure, applying an ElExpressionVisitor instance provided.

The ElExpressionVisitor descendant must be defined statically within the BmmClassVisitor descendant, in such a way that the BmmClassIterator can use it.

## BmmClassIterator

The class BmmCLassIterator is used to iterate over a BmmClass instance structure (including instances of BmmEnumeration), carrying an instance of a descendant of BmmClassVisitor, and calling its routines on the corresponding elements of each objects in the structure. For example when a features of meta-type BmmFunction are encountered in the structure, the call `enterBmmFunction(bmmFunction)` will be made, followed by deeper traversal, followed by `exitBmmFunction(bmmFunction)`. 

## ElExpressionVisitor

As for BmmClassVisitor, this is an abstract visitor containing 'enter' and 'exit' interface suitable for creating descendant classes that will visit an ElExpression instance structure, using the ElExpressionIterator.

## ElExpressionIterator

As for the BmmClassIterator, this class provides the iteration logic for traversing an expression structure with an instance of a descendant of ElExpressionVisitor.

# Testing

Create a test using some created BMM classes that can be defined in bmml files, as can be found in bmmParser/src/test/resources/bmml/pass. Create some new classes using a top class 'Person' and some typical related classes like 'PersonName' and so on. Create test BMML files of sufficient complexity that the visitor can be exercised properly.

