# MicroJava Compiler

A compiler for MicroJava — a Java-like teaching language — that translates source
programs into bytecode for the MicroJava virtual machine. It covers the whole pipeline:
lexical analysis, LALR(1) parsing into an abstract syntax tree, semantic analysis
against a symbol table, and code generation.

```
   program.mj
       │   JFlex          spec/mjlexer.lex
       ▼
    tokens
       │   AST-CUP        spec/mjparser.cup
       ▼
      AST ──────────────► SemanticAnalyzer ──► symbol table
       │                  (context conditions)
       │   CodeGenerator
       ▼
   program.obj ─────────► MicroJava VM
```

## What it implements

- **Lexer** — a JFlex specification producing a CUP-compatible token stream, skipping
  comments and whitespace and reporting the line and column of every lexical error.
- **Parser** — an LALR(1) grammar written for AST-CUP, with no operator-precedence
  shortcuts, building a typed syntax tree. Error recovery lets parsing continue past a
  malformed statement instead of aborting on the first mistake.
- **Semantic analysis** — a visitor over the AST that populates the symbol table and
  enforces the language's context conditions: redeclaration, undeclared symbols, type
  compatibility in assignments and expressions, array indexing, call arity and argument
  types, `break`/`continue` outside a loop, duplicate `case` labels, and the presence
  and signature of `main`.
- **Code generation** — a second visitor emitting MJVM bytecode, resolving forward
  jumps for conditionals, loops, `switch` and the ternary operator by backpatching.

Supported language features: constants, enumerations, global and local variables,
arrays with `length`, methods with parameters and return values, arithmetic and
relational expressions, `if`/`else`, `for` with `break` and `continue`, `switch`/`case`,
the ternary conditional operator, and `read`/`print`.

## Building and running

Requires JDK 8 and Ant. All tools and libraries are in `lib/`.

```bash
ant compile
```

This regenerates the lexer and the parser from their specifications and compiles the
project. The compiler entry point is `rs.ac.bg.etf.pp1.Compiler`, which translates
`test/program.mj` into `test/program.obj`. To disassemble and execute the result on the
virtual machine:

```bash
ant runObj
```

## Layout

Hand-written: the two specifications in `spec/`, and `SemanticAnalyzer`,
`CodeGenerator`, `ActParCounter` and `Compiler` under `src/` and `test/`. Everything in
`src/rs/ac/bg/etf/pp1/ast/`, along with `MJParser.java` and `Yylex.java`, is generated
from the specifications during the build.

## Scope

Implements the specification through Level B: declarations, expressions, arrays,
enumerations, global functions and the full set of control-flow constructs. Classes,
inheritance, virtual method tables and polymorphic dispatch (Level C) are not
implemented.

**Built with:** Java, JFlex, AST-CUP, Apache Ant, log4j.

Coursework project for Compiler Construction (Programski prevodioci 1), School of
Electrical Engineering, University of Belgrade.
