// Sidebar toggle (mobile)
document.addEventListener('DOMContentLoaded', function () {
  var btn = document.querySelector('.menu-btn'), side = document.querySelector('.sidebar');
  if (btn && side) btn.addEventListener('click', function () { side.classList.toggle('open'); });
  // Client-side table search: <input data-search="tableId">
  document.querySelectorAll('input[data-search]').forEach(function (input) {
    var table = document.getElementById(input.getAttribute('data-search'));
    if (!table) return;
    input.addEventListener('input', function () {
      var q = input.value.toLowerCase();
      table.querySelectorAll('tbody tr').forEach(function (row) {
        row.style.display = row.textContent.toLowerCase().includes(q) ? '' : 'none';
      });
    });
  });
});
function confirmDelete(form, label) {
  return confirm('Delete ' + (label || 'this record') + '? This cannot be undone.');
}
