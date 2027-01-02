/**
 * TableFilter : cache les lignes d'un tableau qui ne contiennent pas le texte tapé.
 *
 * Utilisation (dans la JSP) :
 *   <input data-table-filter="roster-table">   <table id="roster-table"> ... </table>
 */
class TableFilter {

    constructor(input, table) {
        this.input = input;
        this.table = table;
        this.input.addEventListener('input', () => this.apply());
    }

    apply() {
        const text = this.input.value.trim().toLowerCase();
        const rows = this.table.tBodies[0].rows;

        for (const row of rows) {
            const content = row.textContent.toLowerCase();
            row.hidden = !content.includes(text);
        }
    }
}

for (const input of document.querySelectorAll('[data-table-filter]')) {
    const table = document.getElementById(input.dataset.tableFilter);
    if (table !== null) {
        new TableFilter(input, table);
    }
}
