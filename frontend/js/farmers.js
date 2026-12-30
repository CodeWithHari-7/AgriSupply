(() => {
  const form = document.getElementById("record-form");
  const modalElement = document.getElementById("record-modal");
  const modal = new bootstrap.Modal(modalElement);
  const body = document.getElementById("table-body");
  const search = document.getElementById("table-search");
  const count = document.getElementById("result-count");
  let farmers = [];
  let editingId = null;
  let pending = false;

  function getId(record) {
    return record.farmerId;
  }

  function render() {
    const query = search.value.trim().toLowerCase();
    const filtered = farmers.filter(item => [item.farmerName, item.phoneNumber, item.address, item.village].some(value => String(value ?? "").toLowerCase().includes(query)));
    count.textContent = `${filtered.length} ${filtered.length === 1 ? "farmer" : "farmers"}`;
    if (!filtered.length) {
      body.innerHTML = `<tr><td colspan="5"><div class="empty-state">${farmers.length ? "No farmers match your search." : "No farmer records found."}</div></td></tr>`;
      return;
    }
    body.innerHTML = filtered.map(item => {
      const id = getId(item);
      const name = window.AgriUi.escape(item.farmerName || "Unnamed farmer");
      const phone = window.AgriUi.escape(item.phoneNumber || "—");
      const address = window.AgriUi.escape(item.address || "—");
      const village = window.AgriUi.escape(item.village || "—");
      return `<tr><td><div class="person-cell"><span class="person-avatar">${name.charAt(0).toUpperCase()}</span><div><strong>${name}</strong><small>ID: ${window.AgriUi.escape(id ?? "—")}</small></div></div></td><td>${phone}</td><td>${address}</td><td>${village}</td><td><div class="action-group"><button class="btn-action" data-action="edit" data-id="${window.AgriUi.escape(id)}" type="button">Edit</button><button class="btn-action danger" data-action="delete" data-id="${window.AgriUi.escape(id)}" type="button">Delete</button></div></td></tr>`;
    }).join("");
  }

  async function load() {
    body.innerHTML = '<tr><td colspan="4"><div class="loading-state"><span class="spinner-border spinner-border-sm"></span> Loading farmers…</div></td></tr>';
    try {
      farmers = window.AgriUi.records(await window.AgriApi.get("farmers"));
      render();
      return true;
    } catch (error) {
      count.textContent = "Unable to load records";
      body.innerHTML = '<tr><td colspan="5"><div class="empty-state">Farmer records could not be loaded.</div></td></tr>';
      window.AgriUi.alert(error.message);
      return false;
    }
  }

  function openForm(record) {
    form.reset();
    form.classList.remove("was-validated");
    editingId = record ? getId(record) : null;
    document.getElementById("modal-title").textContent = record ? "Edit farmer" : "Add farmer";
    document.getElementById("save-record").textContent = record ? "Save changes" : "Save farmer";
    if (record) {
      form.elements.farmerName.value = record.farmerName ?? "";
      form.elements.phoneNumber.value = record.phoneNumber ?? "";
      form.elements.address.value = record.address ?? "";
      form.elements.village.value = record.village ?? "";
    }
    modal.show();
  }

  document.getElementById("add-record").addEventListener("click", () => openForm(null));
  search.addEventListener("input", render);
  body.addEventListener("click", async event => {
    const button = event.target.closest("button[data-action]");
    if (!button) return;
    const record = farmers.find(item => String(getId(item)) === button.dataset.id);
    if (!record || getId(record) === undefined || pending) return;
    if (button.dataset.action === "edit") {
      openForm(record);
      return;
    }
    if (!window.confirm(`Delete ${record.farmerName || "this farmer"}? This cannot be undone.`)) return;
    pending = true;
    try {
      await window.AgriApi.delete("farmers", getId(record));
      if (await load()) window.AgriUi.alert("Farmer deleted successfully.", "success");
    } catch (error) {
      window.AgriUi.alert(error.message);
    } finally {
      pending = false;
    }
  });
  form.addEventListener("submit", async event => {
    event.preventDefault();
    ["farmerName", "address", "village"].forEach(name => {
      form.elements[name].setCustomValidity(form.elements[name].value.trim() ? "" : "This field cannot be blank.");
    });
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
        farmerName: form.elements.farmerName.value.trim(),
        phoneNumber: form.elements.phoneNumber.value.trim(),
        address: form.elements.address.value.trim(),
        village: form.elements.village.value.trim()
      };
      if (editingId === null) await window.AgriApi.post("farmers", data);
      else await window.AgriApi.put("farmers", editingId, data);
      modal.hide();
      if (await load()) window.AgriUi.alert(`Farmer ${editingId === null ? "added" : "updated"} successfully.`, "success");
    } catch (error) {
      window.AgriUi.alert(error.message);
    } finally {
      pending = false;
      save.disabled = false;
    }
  });
  load();
})();
