# Objective

Create a set of kotlin classes for the classes defined in section 10 of the BMM specification, which may be found at https://specifications.openehr.org/releases/LANG/development/bmm.html#_expressions . Each class definition is in the form of a table, preceded by a heading like 'EL_EXPRESSION class', 'EL_TERMINAL class' and so on.

# File locations

Create the new files in ./elModel/src/main/kotlin/elModel 

# Mapping rules

Relating to the BMM specification, the following rules may be used for code generation:

* heaading name, e.g. 'EL_TERMINAL'     -> kotlin class name, in camelCase, e.g. ElTerminal ;
* Inherit row class names               -> convert to camelCase names of inherited classes in kotlin ;
* Rows following the 'Attributes' row contain property definitions -> convert to 'val' declarations in the kotlin classes ;
* Multiplicity '1..1' or '1'            -> use ': Type' in the declaration 
* Multiplicity '0..1'                   -> use ': Type?' in the declaration
* Multiplicity '0..*' or '1..*'         -> use ': MutableList<Type>' in the declaration 
* Description text at top and in 'Meaning' column -> block comments for class, properties or methods
* Function pre-conditions ('Pre_xxx')   - > convert to 'require()' calls in kotlin
* Function post-conditions ('Post_xxx') -> convert to 'check()' calls in kotlin  e.g. 'check(result = definition.signature) {"Result valid"}'
* class invariant                       -> init block with 'require()' calls

