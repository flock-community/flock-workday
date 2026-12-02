package community.flock.eco.workday.application.google.domain.ports

interface GoogleSheetsPort {
    /** Replaces [tag] by [newValue] in every sheet of the spreadsheet. */
    fun findAndReplaceCellByTag(
        sheetId: String,
        tag: String,
        newValue: String,
    )

    /** Writes the rows [values] from the cell that holds [tag]; does nothing when no cell holds it. */
    fun findCellAndInsertRowByTag(
        id: String,
        tag: String,
        values: List<List<Any?>>,
    )
}
