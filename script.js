// ========================================
// Aegaa Shampoo Brand – Simple Interactions
// ========================================

// Helper: check if element is in viewport
function isInViewport(el) {
  const rect = el.getBoundingClientRect();
  return (
    rect.top >= 0 &&
    rect.left >= 0 &&
    rect.bottom <= (window.innerHeight || document.documentElement.clientHeight) &&
    rect.right <= (window.innerWidth || document.documentElement.clientWidth)
  );
}

// Scroll‑reveal animation (plain JS)
const revealElements = document.querySelectorAll('.product-card, .about-img img, .contact-form');
function revealOnScroll() {
  revealElements.forEach(el => {
    if (isInViewport(el)) {
      el.style.opacity = '1';
      el.style.transform = 'translateY(0)';
    }
  });
}
window.addEventListener('scroll', revealOnScroll);
// Initial check in case some are already in view
revealOnScroll();

// Hover ripple effect on buttons (they already have :hover in CSS, but we add a nice effect)
const buttons = document.querySelectorAll('.btn-primary, .btn-secondary');
buttons.forEach(btn => {
  btn.addEventListener('mouseenter', e => {
    const rect = btn.getBoundingClientRect();
    const size = Math.max(rect.width, rect.height);
    const ripple = document.createElement('span');
    ripple.style.cssText = `
      position: absolute;
      background: rgba(255,255,255,0.3);
      border-radius: 50%;
      width: ${size}px;
      height: ${size}px;
      left: ${e.clientX - rect.left - size/2}px;
      top: ${e.clientY - rect.top - size/2}px;
      animation: ripple 0.6s ease-out forwards;
      pointer-events: none;
    `;
    const style = document.createElement('style');
    style.textContent = `
      @keyframes ripple {
        to { opacity: 0; transform: scale(2); }
      }
    `;
    document.head.appendChild(style);
    btn.appendChild(ripple);
    ripple.addEventListener('animationend', () => ripple.remove());
  });
});

// Simple lazy‑load for images (optional)
document.addEventListener('DOMContentLoaded', () => {
  const lazyImages = document.querySelectorAll('img[data-src]');
  if ('IntersectionObserver' in window) {
    const observer = new IntersectionObserver((entries, observer) => {
      entries.forEach(entry => {
        if (entry.isIntersecting) {
          const img = entry.target;
          img.src = img.dataset.src;
          img.removeAttribute('data-src');
          observer.unobserve(img);
        }
      });
    });
    lazyImages.forEach(img => observer.observe(img));
  } else {
    // Fallback: just load immediately
    lazyImages.forEach(img => img.src = img.dataset.src);
  }
});

// Handle Buy Now button clicks
document.querySelectorAll('.buy-btn').forEach(button => {
  button.addEventListener('click', function(e) {
    e.preventDefault();
    const priceElement = this.previousElementSibling;
    const price = priceElement ? priceElement.innerText.trim() : '';
    alert(`Adding to cart – ${price} USD`);
    // TODO: integrate with payment gateway or cart logic
  });
});
