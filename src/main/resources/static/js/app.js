/* Student Management System: frontend logic (plain JavaScript, no libraries) */
(function () {
    'use strict';

    const API = '/api';
    const $ = (id) => document.getElementById(id);

    const el = {
        rows: $('studentRows'), empty: $('emptyMessage'),
        search: $('searchInput'), dept: $('departmentFilter'),
        addBtn: $('addBtn'), importBtn: $('importBtn'), importFile: $('importFile'), importResult: $('importResult'),
        modal: $('modal'), modalTitle: $('modalTitle'), form: $('studentForm'), formError: $('formError'),
        saveBtn: $('saveBtn'), cancelBtn: $('cancelBtn'), toast: $('toast'),
        queryInput: $('queryInput'), queryBtn: $('queryBtn'), queryResult: $('queryResult'), examples: $('queryExamples')
    };

    const fields = ['rollNo', 'name', 'email', 'department', 'yearOfStudy', 'cgpa', 'phone'];
    let students = [];
    let toastTimer = null;

    /* ---------- helpers ---------- */

    function esc(value) {
        return String(value ?? '').replace(/[&<>"']/g, (c) =>
            ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
    }

    async function api(path, options) {
        const response = await fetch(API + path, options);
        if (response.status === 204) return null;
        let body = null;
        try { body = await response.json(); } catch (e) { /* empty body */ }
        if (!response.ok) {
            const error = new Error((body && body.message) || 'Request failed (' + response.status + ')');
            error.fieldErrors = (body && body.fieldErrors) || null;
            throw error;
        }
        return body;
    }

    function showToast(message, isError) {
        el.toast.textContent = message;
        el.toast.classList.toggle('error', !!isError);
        el.toast.classList.remove('hidden');
        clearTimeout(toastTimer);
        toastTimer = setTimeout(() => el.toast.classList.add('hidden'), 3200);
    }

    function cgpaBadge(cgpa) {
        const value = Number(cgpa);
        const level = value >= 8 ? 'high' : value >= 6.5 ? 'mid' : 'low';
        return '<span class="badge ' + level + '">' + value.toFixed(2) + '</span>';
    }

    /* ---------- table ---------- */

    function studentTable(list, withActions) {
        return list.map((s) =>
            '<tr>' +
            '<td>' + esc(s.rollNo) + '</td>' +
            '<td>' + esc(s.name) + '</td>' +
            '<td>' + esc(s.email) + '</td>' +
            '<td>' + esc(s.department) + '</td>' +
            '<td>' + esc(s.yearOfStudy) + '</td>' +
            '<td>' + cgpaBadge(s.cgpa) + '</td>' +
            '<td>' + esc(s.phone || '-') + '</td>' +
            (withActions
                ? '<td class="actions">' +
                  '<button class="btn small" data-action="edit" data-id="' + s.id + '">Edit</button>' +
                  '<button class="btn small danger" data-action="delete" data-id="' + s.id + '">Delete</button></td>'
                : '') +
            '</tr>').join('');
    }

    function renderTable() {
        el.rows.innerHTML = studentTable(students, true);
        el.empty.classList.toggle('hidden', students.length > 0);
    }

    async function loadStudents() {
        const params = new URLSearchParams();
        if (el.search.value.trim()) params.set('q', el.search.value.trim());
        if (el.dept.value) params.set('department', el.dept.value);
        const query = params.toString();
        try {
            students = await api('/students' + (query ? '?' + query : ''));
            renderTable();
        } catch (e) {
            showToast(e.message, true);
        }
    }

    async function loadDepartments() {
        try {
            const departments = await api('/students/departments');
            const selected = el.dept.value;
            el.dept.innerHTML = '<option value="">All departments</option>' +
                departments.map((d) => '<option value="' + esc(d) + '">' + esc(d) + '</option>').join('');
            el.dept.value = departments.includes(selected) ? selected : '';
        } catch (e) {
            showToast(e.message, true);
        }
    }

    /* ---------- dashboard ---------- */

    function renderBars(containerId, entries) {
        const max = Math.max(1, ...entries.map((e) => e[1]));
        $(containerId).innerHTML = entries.length === 0
            ? '<p class="empty">No data yet.</p>'
            : entries.map(([label, value]) =>
                '<div class="bar-row"><span class="bar-label" title="' + esc(label) + '">' + esc(label) + '</span>' +
                '<div class="bar-track"><div class="bar-fill" style="width:' + (value / max) * 100 + '%"></div></div>' +
                '<span class="bar-value">' + value + '</span></div>').join('');
    }

    async function loadStats() {
        try {
            const stats = await api('/analytics');
            $('statTotal').textContent = stats.totalStudents;
            $('statAverage').textContent = Number(stats.averageCgpa).toFixed(2);
            $('statDepartments').textContent = stats.departmentCount;
            $('statTopper').textContent = stats.topper
                ? stats.topper.name + ' (' + Number(stats.topper.cgpa).toFixed(2) + ')' : '-';
            renderBars('chartDepartments', Object.entries(stats.studentsByDepartment));
            renderBars('chartBands', Object.entries(stats.performanceBands));
        } catch (e) {
            showToast(e.message, true);
        }
    }

    async function refreshAll() {
        await Promise.all([loadStudents(), loadDepartments(), loadStats()]);
    }

    /* ---------- add / edit form ---------- */

    function clearErrors() {
        el.formError.textContent = '';
        document.querySelectorAll('[data-error]').forEach((node) => { node.textContent = ''; });
    }

    function openModal(student) {
        clearErrors();
        el.form.reset();
        $('studentId').value = student ? student.id : '';
        el.modalTitle.textContent = student ? 'Edit student' : 'Add student';
        if (student) {
            fields.forEach((f) => { $(f).value = student[f] ?? ''; });
        }
        el.modal.classList.remove('hidden');
        $('rollNo').focus();
    }

    function closeModal() {
        el.modal.classList.add('hidden');
    }

    function readForm() {
        const text = (id) => $(id).value.trim();
        return {
            rollNo: text('rollNo'),
            name: text('name'),
            email: text('email'),
            department: text('department'),
            yearOfStudy: $('yearOfStudy').value === '' ? null : Number($('yearOfStudy').value),
            cgpa: $('cgpa').value === '' ? null : Number($('cgpa').value),
            phone: text('phone') === '' ? null : text('phone')
        };
    }

    async function saveStudent(event) {
        event.preventDefault();
        clearErrors();
        const id = $('studentId').value;
        el.saveBtn.disabled = true;
        try {
            await api('/students' + (id ? '/' + id : ''), {
                method: id ? 'PUT' : 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(readForm())
            });
            closeModal();
            showToast(id ? 'Student updated' : 'Student added');
            await refreshAll();
        } catch (e) {
            if (e.fieldErrors) {
                Object.entries(e.fieldErrors).forEach(([field, message]) => {
                    const node = document.querySelector('[data-error="' + field + '"]');
                    if (node) node.textContent = message;
                });
            }
            el.formError.textContent = e.message;
        } finally {
            el.saveBtn.disabled = false;
        }
    }

    async function deleteStudent(id) {
        const student = students.find((s) => String(s.id) === String(id));
        if (!student || !window.confirm('Delete ' + student.name + ' (' + student.rollNo + ')?')) return;
        try {
            await api('/students/' + id, { method: 'DELETE' });
            showToast('Student deleted');
            await refreshAll();
        } catch (e) {
            showToast(e.message, true);
        }
    }

    /* ---------- CSV import ---------- */

    async function importCsv() {
        const file = el.importFile.files[0];
        if (!file) return;
        const data = new FormData();
        data.append('file', file);
        try {
            const result = await api('/import', { method: 'POST', body: data });
            let html = '<strong>' + result.imported + ' imported</strong>, ' + result.skipped +
                ' skipped (' + result.totalRows + ' rows in the file).';
            if (result.errors.length > 0) {
                html += '<ul>' + result.errors.map((m) => '<li>' + esc(m) + '</li>').join('') + '</ul>';
            }
            el.importResult.innerHTML = html;
            el.importResult.classList.remove('hidden');
            await refreshAll();
        } catch (e) {
            showToast(e.message, true);
        } finally {
            el.importFile.value = '';
        }
    }

    /* ---------- smart query ---------- */

    async function askQuestion() {
        const question = el.queryInput.value.trim();
        if (!question) {
            showToast('Please type a question', true);
            return;
        }
        el.queryBtn.disabled = true;
        try {
            const result = await api('/query', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ question })
            });
            let html = '<p class="answer">' + esc(result.answer) + '</p>' +
                '<p class="understood">Understood as: ' + esc(result.interpretedAs) + '</p>';
            if (result.students.length > 0) {
                html += '<div class="table-wrap"><table><thead><tr><th>Roll no</th><th>Name</th><th>Email</th>' +
                    '<th>Dept</th><th>Year</th><th>CGPA</th><th>Phone</th></tr></thead><tbody>' +
                    studentTable(result.students, false) + '</tbody></table></div>';
            }
            el.queryResult.innerHTML = html;
            el.queryResult.classList.remove('hidden');
        } catch (e) {
            showToast(e.fieldErrors && e.fieldErrors.question ? e.fieldErrors.question : e.message, true);
        } finally {
            el.queryBtn.disabled = false;
        }
    }

    /* ---------- events ---------- */

    let searchTimer = null;
    el.search.addEventListener('input', () => {
        clearTimeout(searchTimer);
        searchTimer = setTimeout(loadStudents, 250);
    });
    el.dept.addEventListener('change', loadStudents);
    el.addBtn.addEventListener('click', () => openModal(null));
    el.cancelBtn.addEventListener('click', closeModal);
    el.modal.addEventListener('click', (e) => { if (e.target === el.modal) closeModal(); });
    document.addEventListener('keydown', (e) => { if (e.key === 'Escape') closeModal(); });
    el.form.addEventListener('submit', saveStudent);

    el.rows.addEventListener('click', (e) => {
        const button = e.target.closest('button[data-action]');
        if (!button) return;
        const id = button.getAttribute('data-id');
        if (button.getAttribute('data-action') === 'edit') {
            openModal(students.find((s) => String(s.id) === String(id)));
        } else {
            deleteStudent(id);
        }
    });

    el.importBtn.addEventListener('click', () => el.importFile.click());
    el.importFile.addEventListener('change', importCsv);

    el.queryBtn.addEventListener('click', askQuestion);
    el.queryInput.addEventListener('keydown', (e) => { if (e.key === 'Enter') askQuestion(); });
    el.examples.addEventListener('click', (e) => {
        if (e.target.classList.contains('chip')) {
            el.queryInput.value = e.target.textContent;
            askQuestion();
        }
    });

    refreshAll();
})();
