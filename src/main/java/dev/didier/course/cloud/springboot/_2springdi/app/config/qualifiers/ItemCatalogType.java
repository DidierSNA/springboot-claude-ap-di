package dev.didier.course.cloud.springboot._2springdi.app.config.qualifiers;

/** Catálogos de ítems disponibles como beans List<Item>. */
public enum ItemCatalogType {
    /** Productos de oficina e informática, definidos en código. */
    OFFICE,
    /** Productos de supermercado, definidos en código. */
    GROCERY,
    /** Útiles escolares leídos de data/school-supplies.json. */
    SCHOOL_SUPPLIES
}
