package id.pundi.app.domain.model

/** Status anggaran: Aman < 80%, Waspada 80–99%, Terlampaui ≥ 100%. */
enum class BudgetStatus { AMAN, WASPADA, TERLAMPAUI }
