# Graphviz

Ref: [graphviz-15.1.0](https://graphviz.org/download/)

# Description

Graphviz is an open-source graph visualization software. It represents structural information as diagrams of abstract
graphs and networks. In software development, it is often used to visualize:

* Package and module dependencies.
* Class hierarchies.
* Database schemas.
* State machines and workflows (such as SAGA patterns in microservices).

# Maven plugin

> Ref [depgraph-maven-plugin](https://github.com/ferstl/depgraph-maven-plugin)

Dependency graph:

```
mvn com.github.ferstl:depgraph-maven-plugin:aggregate -DcreateImage=true -DreduceEdges=false
```
