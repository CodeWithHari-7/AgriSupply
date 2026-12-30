(() => {
  const form = document.getElementById("record-form");
  const modal = new bootstrap.Modal(document.getElementById("record-modal"));
  const body = document.getElementById("table-body");
  const search = document.getElementById("table-search");
  const count = document.getElementById("result-count");
  let fertilizers = [];
  let editingId = null;
  let pending = false;

  function getId(record) { return record.fertilizerId; }

  function render() {
    const query = search.value.trim().toLowerCase();
    const filtered = fertilizers.filter(item => [item.fertilizerName, item.fertilizerType].some(value => String(value ?? "").toLowerCase().includes(query)));
    count.textContent = `${filtered.length} ${filtered.length === 1 ? "product" : "products"}`;
    if (!filtered.length) {
      body.innerHTML = `<tr><td colspan="6"><div class="empty-state">${fertilizers.length ? "No fertilizers match your search." : "No fertilizer records found."}</div></td></tr>`;
      return;
    }
    body.innerHTML = filtered.map(item => {
      const id = getId(item);
      const name = window.AgriUi.escape(item.fertilizerName || "Unnamed fertilizer");
      return `<tr><td><div class="person-cell"><span class="person-avatar">✳</span><div><strong>${name}</strong><small>ID: ${window.AgriUi.escape(id ?? "—")}</small></div></div></td><td>${window.AgriUi.escape(item.fertilizerType || "—")}</td><td>${window.AgriUi.escape(item.price ?? "—")}</td><td><strong>${window.AgriUi.escape(item.availableQuantity ?? "—")}</strong></td><td>${window.AgriUi.escape(item.minimumStockLevel ?? "—")}</td><td><div class="action-group"><button class="btn-action" data-action="edit" data-id="${window.AgriUi.escape(id)}" type="button">Edit / stock</button><button class="btn-action danger" data-action="delete" data-id="${window.AgriUi.escape(id)}" type="button">Delete</button></div></td></tr>`;
    }).join("");
  }

  async function load() {
    body.innerHTML = '<tr><td colspan="6"><div class="loading-state"><span class="spinner-border spinner-border-sm"></span> Loading fertilizers…</div></td></tr>';
    try {
      fertilizers = window.AgriUi.records(await window.AgriApi.get("fertilizers"));
      render();
      return true;
    } catch (error) {
      count.textContent = "Unable to load records";
      body.innerHTML = '<tr><td colspan="6"><div class="empty-state">Fertilizers could not be loaded.</div></td></tr>';
      window.AgriUi.alert(error.message);
      return false;
    }
  }

  function openForm(record) {
    form.reset();
    form.classList.remove("was-validated");
    editingId = record ? getId(record) : null;
    document.getElementById("modal-title").textContent = record ? "Edit fertilizer" : "Add fertilizer";
    document.getElementById("save-record").textContent = record ? "Save changes" : "Save fertilizer";
    if (record) {
      form.elements.fertilizerName.value = record.fertilizerName ?? "";
      form.elements.fertilizerType.value = record.fertilizerType ?? "";
      form.elements.price.value = record.price ?? "";
      form.elements.availableQuantity.value = record.availableQuantity ?? "";
      form.elements.minimumStockLevel.value = record.minimumStockLevel ?? "";
    }
    modal.show();
  }

  document.getElementById("add-record").addEventListener("click", () => openForm(null));
  search.addEventListener("input", render);
  body.addEventListener("click", async event => {
    const button = event.target.closest("button[data-action]");
    if (!button) return;
    const record = fertilizers.find(item => String(getId(item)) === button.dataset.id);
    if (!record || getId(record) === undefined || pending) return;
    if (button.dataset.action === "edit") {
      openForm(record);
      return;
    }
    if (!window.confirm(`Delete ${record.fertilizerName || "this fertilizer"}? This cannot be undone.`)) return;
    pending = true;
    try {
      await window.AgriApi.delete("fertilizers", getId(record));
      if (await load()) window.AgriUi.alert("Fertilizer deleted successfully.", "success");
    } catch (error) {
      window.AgriUi.alert(error.message);
    } finally {
      pending = false;
    }
  });
  form.addEventListener("submit", async event => {
    event.preventDefault();
    ["fertilizerName", "fertilizerType"].forEach(name => {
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
        fertilizerName: form.elements.fertilizerName.value.trim(),
        fertilizerType: form.elements.fertilizerType.value.trim(),
        price: Number(form.elements.price.value),
        availableQuantity: Number(form.elements.availableQuantity.value),
        minimumStockLevel: Number(form.elements.minimumStockLevel.value)
      };
      if (editingId === null) await window.AgriApi.post("fertilizers", data);
      else await window.AgriApi.put("fertilizers", editingId, data);
      modal.hide();
      if (await load()) window.AgriUi.alert(`Fertilizer ${editingId === null ? "added" : "updated"} successfully.`, "success");
    } catch (error) {
      window.AgriUi.alert(error.message);
    } finally {
      pending = false;
      save.disabled = false;
    }
  });
  load();
})();
