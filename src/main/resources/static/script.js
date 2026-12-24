// Simple cart state (kept in memory)
let cart = {
  items: [],                      // each item: {productName, priceInr, quantity}
  get total() { return this.items.reduce((s,i)=>s+i.priceInr*i.quantity,0); }
};

// toggle dropdown visibility
function toggleCart() {
  const dd = document.getElementById('cart-dropdown');
  dd.classList.toggle('open');
}

// add item from the “Buy Now” button
function addToCart(productName, priceInr, qty = 1) {
  cart.items.push({productName, priceInr, quantity: qty});
  document.getElementById('cart-badge').textContent = cart.items.length;
  renderCart();
}

// render the dropdown list
function renderCart() {
  const ul = document.getElementById('cart-items');
  ul.innerHTML = '';
  cart.items.forEach(i => {
    const li = document.createElement('li');
    li.textContent = `${i.productName} – ₹${i.priceInr.toFixed(2)} × ${i.quantity}`;
    ul.appendChild(li);
  });
  document.getElementById('cart-badge').textContent = cart.items.length;
}

// When the user clicks “Checkout”, send the cart to the Spring backend
document.getElementById('checkout-btn').addEventListener('click', () => {
  fetch('/cart/checkout', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      items: cart.items.map(i => ({
        productName: i.productName,
        quantity: i.quantity,
        priceInr: i.priceInr
      }))
    })
  })
  .then(res => res.json())
  .then(data => {
    alert(`Order #${data.id} created – status: ${data.status}`);
    // hide the dropdown
    document.getElementById('cart-dropdown').classList.remove('open');
    // reset cart locally
    cart = { items: [] };
    document.getElementById('cart-badge').textContent = '0';
  })
  .catch(err => console.error('Checkout failed', err));
}