document.getElementById('sqlInput').addEventListener('keydown', function (event) {
    if (event.key === 'Enter' && !event.shiftKey) {
        event.preventDefault();
        executeSQL();
    }
});

async function executeSQL() {
    const sqlQuery = document.getElementById('sqlInput').value;
    const resultArea = document.getElementById('resultArea');

    resultArea.innerHTML = `
            <div class="d-flex align-items-center">
                <strong>Đang xử lý...</strong>
                <div class="spinner-border ms-auto" role="status" aria-hidden="true"></div>
            </div>`;

    try {
        const response = await fetch('/api/sql/execute', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ query: sqlQuery })
        });

        const data = await response.json();

        if (!response.ok) {
            resultArea.innerHTML = `<div class="alert alert-danger" role="alert"><b>Lỗi thực thi SQL:</b> ${data.error}</div>`;
            return;
        }

        if (data.length === 0) {
            resultArea.innerHTML = '<div class="alert alert-warning" role="alert">Truy vấn thành công nhưng không có dữ liệu (0 rows).</div>';
            return;
        }

        const columns = Object.keys(data[0]);
        let tableHTML = '<table class="table table-striped table-bordered table-hover">';

        tableHTML += '<thead class="table-dark">';
        tableHTML += '<tr>';
        columns.forEach(col => {
            tableHTML += `<th scope="col">${col}</th>`;
        });
        tableHTML += '</tr>';
        tableHTML += '</thead>';

        tableHTML += '<tbody>';
        data.forEach(row => {
            tableHTML += '<tr>';
            columns.forEach(col => {
                let cellValue = row[col] !== null ? row[col] : '<i class="text-muted">null</i>';
                tableHTML += `<td>${cellValue}</td>`;
            });
            tableHTML += '</tr>';
        });
        tableHTML += '</tbody>';
        tableHTML += '</table>';

        resultArea.innerHTML = tableHTML;

    } catch (error) {
        resultArea.innerHTML = `<div class="alert alert-danger" role="alert"><b>Lỗi kết nối:</b> Không thể kết nối đến server Spring Boot!</div>`;
    }
}