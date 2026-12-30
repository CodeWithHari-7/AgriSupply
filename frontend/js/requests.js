(() => {
  const form = document.getElementById("record-form");
  const modal = new bootstrap.Modal(document.getElementById("record-modal"));
  const rejectForm = document.getElementById("reject-form");
  const rejectModal = new bootstrap.Modal(document.getElementById("reject-modal"));
  const body = document.getElementById("table-body");
  const search = document.getElementById("table-search");
  const count = document.getElementById("result-count");
  let requests = [];
  let pending = false;
  let rejectingId = null;

  function getId(record) { return record.requestId; }

  function render() {
    const query = search.value.trim().toLowerCase();
    const filtered = requests.filter(item => [item.farmerId, item.fertilizerId, item.requestId, item.requestStatus, item.rejectionReason].some(value => String(value ?? "").toLowerCase().includes(query)));
    count.textContent = `${filtered.length} ${filtered.length === 1 ? "request" : "requests"}`;
    if (!filtered.length) {
      body.innerHTML = `<tr><td colspan="6"><div class="empty-state">${requests.length ? "No requests match your search." : "No requests found."}</div></td></tr>`;
      return;
    }
    body.innerHTML = filtered.map(item => {
      const id = getId(item);
      const status = String(item.requestStatus || "unknown").toLowerCase();
      const statusClass = ["pending", "approved", "rejected"].includes(status) ? `status-${status}` : "status-other";
      const actions = status === "pending"
        ? `<button class="btn-action" data-action="approve" data-id="${window.AgriUi.escape(id)}" type="button">Approve</button><button class="btn-action danger" data-action="reject" data-id="${window.AgriUi.escape(id)}" type="button">Reject</button>`
        : "—";
      const rejection = item.rejectionReason ? `<small class="d-block mt-1">${window.AgriUi.escape(item.rejectionReason)}</small>` : "";
      return `<tr><td><strong>${window.AgriUi.escape(item.farmerId ?? "—")}</strong></td><td>${window.AgriUi.escape(item.fertilizerId ?? "—")}</td><td>${window.AgriUi.escape(item.requestedQuantity ?? "—")}</td><td>${window.AgriUi.escape(item.requestDate ?? "—")}</td><td><span class="status-pill ${statusClass}">${window.AgriUi.escape(status)}</span>${rejection}</td><td><div class="action-group">${actions}</div></td></tr>`;
    }).join("");
  }

  async function load() {
    body.innerHTML = '<tr><td colspan="6"><div class="loading-state"><span class="spinner-border spinner-border-sm"></span> Loading requests…</div></td></tr>';
    try {
      requests = window.AgriUi.records(await window.AgriApi.get("requests"));
      render();
      return true;
    } catch (error) {
      count.textContent = "Unable to load records";
      body.innerHTML = '<tr><td colspan="6"><div class="empty-state">Requests could not be loaded.</div></td></tr>';
      window.AgriUi.alert(error.message);
      return false;
    }
  }

  document.getElementById("add-record").addEventListener("click", () => {
    form.reset();
    form.classList.remove("was-validated");
    modal.show();
  });
  search.addEventListener("input", render);
  body.addEventListener("click", async event => {
    const button = event.target.closest("button[data-action]");
    if (!button || pending) return;
    const item = requests.find(record => String(getId(record)) === button.dataset.id);
    if (!item || getId(item) === undefined) return;
    if (button.dataset.action === "reject") {
      rejectingId = getId(item);
      rejectForm.reset();
      rejectForm.classList.remove("was-validated");
      rejectModal.show();
      return;
    }
    pending = true;
    try {
      await window.AgriApi.requestAction(getId(item), "approve");
      if (await load()) window.AgriUi.alert("Request approved successfully.", "success");
    } catch (error) {
      window.AgriUi.alert(error.message);
    } finally {
      pending = false;
    }
  });
  form.addEventListener("submit", async event => {
    event.preventDefault();
    if (!form.checkValidity()) {
      form.classList.add("was-validated");
      return;
    }
    if (pending) return;
    pending = true;
    const save = document.getElementById("save-record");
    save.disabled = true;
    try {
      const data = {
        farmerId: Number(form.elements.farmerId.value),
        fertilizerId: Number(form.elements.fertilizerId.value),
        requestedQuantity: Number(form.elements.requestedQuantity.value)
      };
      await window.AgriApi.post("requests", data);
      modal.hide();
      if (await load()) window.AgriUi.alert("Request submitted successfully.", "success");
    } catch (error) {
      window.AgriUi.alert(error.message);
    } finally {
      pending = false;
      save.disabled = false;
    }
  });
  rejectForm.addEventListener("submit", async event => {
    event.preventDefault();
    rejectForm.elements.rejectionReason.setCustomValidity(
      rejectForm.elements.rejectionReason.value.trim() ? "" : "A rejection reason is required."
    );
    if (!rejectForm.checkValidity()) {
      rejectForm.classList.add("was-validated");
      return;
    }
    if (pending || rejectingId === null) return;
    pending = true;
    const submit = document.getElementById("reject-submit");
    submit.disabled = true;
    try {
      await window.AgriApi.requestAction(rejectingId, "reject", {
        rejectionReason: rejectForm.elements.rejectionReason.value.trim()
      });
      rejectingId = null;
      rejectModal.hide();
      if (await load()) window.AgriUi.alert("Request rejected successfully.", "success");
    } catch (error) {
      window.AgriUi.alert(error.message);
    } finally {
      pending = false;
      submit.disabled = false;
    }
  });
  rejectForm.elements.rejectionReason.addEventListener("input", () => {
    rejectForm.elements.rejectionReason.setCustomValidity("");
  });
  load();
})();
