async function loadMenuData() {
   const params = [];
   if (restaurantSelect.value) params.push(`restaurant=${restaurantSelect.value}`);
   if (categorySelect.value) params.push(`category=${categorySelect.value}`);
   const url = params.length ? `/api/menu?${params.join("&")}` : null;
   if (!url) return { items: [] };
   const res = await fetch(url);
   const data = await res.json();
   if (!res.ok) throw new Error(data.error || "Menü verisi yüklenemedi");
   return data;
  }

async function loadRestaurants(category) {
  const res = await fetch("/api/restaurants?category=" + (category || ""));
  if (!res.ok) throw new Error("Restoran verisi yüklenemedi");
  return await res.json();
}

function formatPrice(price) {
  return `${price} ₺`;
}

async function updateRestaurantOptions() {
  const selectedCategory = categorySelect.value;
  const restaurants = await loadRestaurants(selectedCategory);

  restaurantSelect.innerHTML = `
    <option value="">Tüm restoranlar</option>
    ${restaurants.map((name) => `<option value="${name}">${name}</option>`).join("")}
  `;
}

async function renderMenu() {
     const selectedRestaurant = restaurantSelect.value;

     // If no restaurant is selected, show empty menu
     if (!selectedRestaurant) {
       menuList.innerHTML = "";
       return;
     }

     try {
       const data = await loadMenuData();
        
       // Handle different response formats
       if (Array.isArray(data)) {
         currentMenuItems = data;
       } else if (data.items) {
         currentMenuItems = data.items;
       } else if (typeof data === 'object' && data !== null && !data.error) {
         currentMenuItems = Object.values(data).flatMap(restaurant => restaurant.items || []);
       } else {
         currentMenuItems = [];
       }

       if (currentMenuItems.length === 0) {
         menuList.innerHTML = "<p>Seçilen kategoride menü bulunamadı.</p>";
         return;
       }

       menuList.innerHTML = currentMenuItems
        .map(
          (item) => `
          <article class="menu-card">
            <div>
              <h4>${item.name}</h4>
              <p>${item.description}</p>
              <p class="price">${formatPrice(item.price)}</p>
            </div>
            <button onclick="addToBasket(${item.id})">Ekle</button>
          </article>`
        )
        .join("");
    } catch (error) {
      menuList.innerHTML = `<p>Menü yüklenirken bir hata oluştu: ${error.message}</p>`;
    }
  }

const menuList = document.getElementById("menuList");
const basketItems = document.getElementById("basketItems");
const totalAmount = document.getElementById("totalAmount");
const placeOrder = document.getElementById("placeOrder");
const orderPanel = document.getElementById("orderPanel");
const categorySelect = document.getElementById("categorySelect");
const restaurantSelect = document.getElementById("restaurantSelect");

const basket = new Map();
let currentMenuItems = [];

function updateBasket() {
  const entries = Array.from(basket.values());
  basketItems.innerHTML = entries.length
    ? entries
        .map(
          (item) => `
          <div class="basket-item">
            <span>${item.name} x${item.quantity}</span>
            <strong>${formatPrice(item.price * item.quantity)}</strong>
            <button onclick="removeFromBasket(${item.id})">Sil</button>
          </div>`
        )
        .join("")
    : "<p>Sepetinize yemek ekleyin.</p>";

  const total = entries.reduce((sum, item) => sum + item.price * item.quantity, 0);
  totalAmount.textContent = formatPrice(total);
}

function addToBasket(id) {
  const item = currentMenuItems.find((menu) => menu.id === id);
  if (!item) return;

  if (basket.has(id)) {
    basket.get(id).quantity += 1;
  } else {
    basket.set(id, { ...item, quantity: 1 });
  }

  updateBasket();
}

function removeFromBasket(id) {
   if (!basket.has(id)) return;

   const item = basket.get(id);
   if (item.quantity > 1) {
     item.quantity -= 1;
     basket.set(id, item);
   } else {
     basket.delete(id);
   }

   updateBasket();
}

document.addEventListener("DOMContentLoaded", () => {
    updateRestaurantOptions();
    renderMenu();
    updateBasket();

    categorySelect.addEventListener("change", () => {
      updateRestaurantOptions();
      renderMenu();
    });
    restaurantSelect.addEventListener("change", () => {
      renderMenu();
    });
    placeOrder.addEventListener("click", () => {
      if (basket.size === 0) {
        alert("Lütfen sipariş vermek için sepete bir ürün ekleyin.");
        return;
      }
      // Store basket items in localStorage for later retrieval
      const basketItemsData = Array.from(basket.values()).map((item) => ({
        name: item.name,
        quantity: item.quantity,
        price: item.price
      }));
      localStorage.setItem('orderItems', JSON.stringify(basketItemsData));
      // Store total amount in localStorage
      const totalAmountText = totalAmount.textContent;
      localStorage.setItem('orderTotal', totalAmountText);
      // Store selected restaurant in localStorage
      localStorage.setItem('selectedRestaurant', restaurantSelect.value);
      // Clear basket and update UI
      basket.clear();
      updateBasket();
      // Redirect to communication info page
      window.location.href = "communication_info.html";
    });
});