const API_URL = "http://localhost:8080/users"; // make sure you have a GET endpoint to fetch the current user

const usernameSpan = document.getElementById("username");
const emailSpan = document.getElementById("email");

const editModal = document.getElementById("editModal");
const editUsernameInput = document.getElementById("editUsername");
const editEmailInput = document.getElementById("editEmail");
const editPasswordInput = document.getElementById("editPassword");

const editForm = document.getElementById("editForm");
const editBtn = document.getElementById("editProfileBtn");
const cancelEdit = document.getElementById("cancelEdit");

// Fetch current user profile
async function fetchProfile() {
  const res = await fetch(API_URL + "/me"); // endpoint should return current logged-in user
  const user = await res.json();
  usernameSpan.textContent = user.username;
  emailSpan.textContent = user.email;

  // prefill edit form
  editUsernameInput.value = user.username;
  editEmailInput.value = user.email;
}

// Open / Close modal
editBtn.onclick = () => {
  editModal.classList.remove("hidden");
  requestAnimationFrame(() => {
    const content = editModal.querySelector(".modal-content");
    content.classList.remove("opacity-0", "scale-90");
    content.classList.add("opacity-100", "scale-100");
  });
};

cancelEdit.onclick = () => {
  const content = editModal.querySelector(".modal-content");
  content.classList.remove("opacity-100", "scale-100");
  content.classList.add("opacity-0", "scale-90");
  setTimeout(() => editModal.classList.add("hidden"), 200);
};

// Submit edited profile
editForm.addEventListener("submit", async e => {
  e.preventDefault();
  const data = {
    username: editUsernameInput.value,
    email: editEmailInput.value,
    password: editPasswordInput.value // leave empty if unchanged
  };

  const res = await fetch(API_URL + "/me", {
    method: "PUT",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(data)
  });

  if (res.ok) {
    fetchProfile();
    cancelEdit.click();
    alert("Profile updated successfully!");
  } else {
    alert("Failed to update profile.");
  }
});

// Initialize
fetchProfile();

document.addEventListener('DOMContentLoaded', () => {
  const table = document.querySelector('table');

  if (!table) return;

  table.addEventListener('click', (e) => {
    const deleteBtn = e.target.closest('.delete-btn');
    if (deleteBtn) {
      const id = deleteBtn.dataset.id;
      const row = table.querySelector(`tr[data-id="${id}"]`);
      const name = row?.querySelector('.product-name')?.textContent?.trim() || 'product';
      if (confirm(`Delete "${name}" (ID: ${id})? This action is client-side only.`)) {
        // client-side removal
        if (row) row.remove();
        console.log('Deleted (client-side):', { id, name });
      }
      return;
    }

    const buyBtn = e.target.closest('.buy-btn');
    if (buyBtn) {
      const id = buyBtn.dataset.id;
      const row = table.querySelector(`tr[data-id="${id}"]`);
      const name = row?.querySelector('.product-name')?.textContent?.trim() || 'product';
      const priceText = row?.querySelector('.product-price')?.textContent?.replace('$','') || '0';
      const price = parseFloat(priceText) || 0;
      if (confirm(`Buy "${name}" for $${price.toFixed(2)}? This is a client-side demo.`)) {
        alert(`Purchase confirmed for "${name}". (Demo)`);
        console.log('Bought (client-side):', { id, name, price });
      } else {
        console.log('Purchase canceled for id:', id);
      }
      return;
    }
  });
});
