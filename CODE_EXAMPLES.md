# 💡 Code Examples & Best Practices

## Table of Contents
1. [CSS Best Practices](#css-best-practices)
2. [HTML Best Practices](#html-best-practices)
3. [JavaScript Best Practices](#javascript-best-practices)
4. [Component Examples](#component-examples)
5. [Reusable Patterns](#reusable-patterns)

---

## CSS Best Practices

### ✅ DO: Use CSS Variables
```css
/* Good - Maintainable and consistent */
:root {
  --primary-color: #0d6efd;
  --transition: all 0.3s ease-in-out;
}

.button {
  background-color: var(--primary-color);
  transition: var(--transition);
}
```

### ❌ DON'T: Hard-code Colors
```css
/* Bad - Not maintainable */
.button {
  background-color: #0d6efd;
  transition: all 0.3s ease-in-out;
}
```

### ✅ DO: Group Related Styles
```css
/* Good - Organized and easy to find */
/* ============================================
   BUTTON STYLES
   ============================================ */

.btn {
  font-weight: 600;
  padding: 10px 20px;
  border-radius: 8px;
  transition: var(--transition);
}

.btn-primary {
  background: linear-gradient(135deg, #0d6efd 0%, #0b5ed7 100%);
}

.btn-warning {
  background: linear-gradient(135deg, #ffc107 0%, #ffb300 100%);
}
```

### ✅ DO: Use Mobile-First Approach
```css
/* Good - Mobile first, then enhance */
.card {
  width: 100%;
  margin-bottom: 1rem;
}

@media (min-width: 768px) {
  .card {
    width: 50%;
  }
}

@media (min-width: 1200px) {
  .card {
    width: 33.33%;
  }
}
```

### ✅ DO: Use Meaningful Class Names
```css
/* Good - Clear and descriptive */
.card-sh {
  box-shadow: var(--shadow-md);
}

.section-title {
  font-size: 2rem;
  border-bottom: 3px solid #ffc107;
}

.nav-link {
  font-weight: 500;
}
```

### ✅ DO: Use Shorthand Properties
```css
/* Good - Concise */
.button {
  padding: 10px 20px;
  margin: 0.5rem auto;
  border-radius: 8px;
}

/* Instead of */
.button {
  padding-top: 10px;
  padding-right: 20px;
  padding-bottom: 10px;
  padding-left: 20px;
  margin-top: 0.5rem;
  margin-right: auto;
  margin-bottom: 0.5rem;
  margin-left: auto;
}
```

---

## HTML Best Practices

### ✅ DO: Use Semantic HTML
```html
<!-- Good - Semantic and accessible -->
<header>
  <nav class="navbar">
    <!-- Navigation items -->
  </nav>
</header>

<main>
  <section id="products">
    <article class="product">
      <h2>Product Name</h2>
      <p>Description</p>
    </article>
  </section>
</main>

<footer>
  <!-- Footer content -->
</footer>
```

### ❌ DON'T: Use Non-Semantic Markup
```html
<!-- Bad - Not semantic -->
<div id="header">
  <div id="nav">
    <!-- Navigation items -->
  </div>
</div>

<div id="content">
  <div id="products">
    <!-- Products -->
  </div>
</div>

<div id="footer">
  <!-- Footer -->
</div>
```

### ✅ DO: Use Proper Heading Hierarchy
```html
<!-- Good - Proper hierarchy -->
<h1>Main Title</h1>
<h2>Section Title</h2>
<h3>Subsection Title</h3>
<h4>Details</h4>
```

### ❌ DON'T: Skip Heading Levels
```html
<!-- Bad - Skipped h2 and h3 -->
<h1>Main Title</h1>
<h4>Details</h4>
```

### ✅ DO: Add Alt Text to Images
```html
<!-- Good - Descriptive alt text -->
<img src="product.jpg" alt="Blue wireless headphones with noise cancellation">
```

### ✅ DO: Use ARIA Labels When Needed
```html
<!-- Good - Accessible -->
<button aria-label="Close menu" class="btn-close"></button>
<div aria-live="polite" role="alert"></div>
```

### ✅ DO: Use Form Elements Correctly
```html
<!-- Good - Proper form structure -->
<form>
  <div class="form-group">
    <label for="email">Email Address</label>
    <input type="email" id="email" class="form-control" required>
  </div>
  
  <div class="form-group">
    <label for="password">Password</label>
    <input type="password" id="password" class="form-control" required>
  </div>
  
  <button type="submit" class="btn btn-primary">Login</button>
</form>
```

---

## JavaScript Best Practices

### ✅ DO: Check for Element Existence
```javascript
// Good - Check if element exists
var $registerForm = $("#userRegister");
if ($registerForm.length) {
  $registerForm.validate({
    rules: { /* ... */ }
  });
}
```

### ✅ DO: Use Descriptive Variable Names
```javascript
// Good - Clear naming
var $emailInput = $("#email");
var isFormValid = true;
var userErrorCount = 0;
```

### ❌ DON'T: Use Single Letter Variables (except loop iterators)
```javascript
// Bad - Not descriptive
var x = $("#form");
var y = true;
var z = 0;
```

### ✅ DO: Use Consistent Error Handling
```javascript
// Good - Consistent error structure
function showErrorMessage(message) {
  var alertHtml = '<div class="alert alert-danger alert-dismissible fade show">' +
    '❌ ' + message +
    '<button type="button" class="btn-close" data-bs-dismiss="alert"></button>' +
    '</div>';
  $('body').prepend(alertHtml);
  setTimeout(function() {
    $('.alert').fadeOut('slow', function() {
      $(this).remove();
    });
  }, 3000);
}
```

### ✅ DO: Use Event Delegation
```javascript
// Good - Event delegation for dynamic elements
$(document).on('click', '.delete-btn', function() {
  var itemId = $(this).data('id');
  deleteItem(itemId);
});
```

### ✅ DO: Cache jQuery Selectors
```javascript
// Good - Cache selector
var $form = $("#myForm");
var $inputs = $form.find("input");

$inputs.on('change', function() {
  // Use cached reference
});
```

### ❌ DON'T: Re-query the Same Element Multiple Times
```javascript
// Bad - Multiple queries
$("#myForm").find("input").on('change', function() { });
$("#myForm").find("button").on('click', function() { });
$("#myForm").addClass('active');
```

### ✅ DO: Add Comments for Complex Logic
```javascript
// Good - Well commented
jQuery.validator.addMethod('lettersonly', function(value, element) {
  // Regex explanation: ^[^-\s] - starts with non-dash/space
  // [a-zA-Z_\s-]+ - contains only letters, underscores, spaces, or dashes
  return /^[^-\s][a-zA-Z_\s-]+$/.test(value);
});
```

---

## Component Examples

### Example 1: Enhanced Product Card
```html
<div class="col-md-3 col-sm-6 col-12">
  <div class="card card-sh mb-4">
    <div style="position: relative; overflow: hidden; height: 200px; background-color: #f0f0f0;">
      <img src="product.jpg" class="card-img-top" alt="Product Name" width="100%" height="200px" style="object-fit: cover;">
      <div style="position: absolute; top: 10px; right: 10px; background-color: #ffc107; color: #000; padding: 5px 10px; border-radius: 8px; font-weight: 700;">
        🆕 NEW
      </div>
    </div>
    <div class="card-body">
      <h6 class="card-title" style="min-height: 40px;">
        <a href="/product/123" class="text-decoration-none" style="color: #0d6efd;">Product Title</a>
      </h6>
      <p class="text-muted mb-2" style="font-size: 0.9rem;">Premium Quality Product</p>
      <div class="d-flex justify-content-between align-items-center">
        <span style="color: #0d6efd; font-weight: 700; font-size: 1.2rem;">View Details →</span>
      </div>
    </div>
  </div>
</div>
```

### Example 2: Styled Form Input
```html
<div class="form-group">
  <label class="form-label" for="email">Email Address</label>
  <input 
    type="email" 
    id="email" 
    class="form-control" 
    placeholder="Enter your email"
    required
  >
  <small class="error" id="email-error"></small>
</div>
```

### Example 3: Enhanced Button
```html
<!-- Primary Button -->
<button class="btn btn-primary" style="font-weight: 700; padding: 12px 30px;">
  <i class="fa-solid fa-arrow-right"></i> Browse All Products
</button>

<!-- Warning Button -->
<button class="btn btn-warning" style="font-weight: 700; padding: 10px 20px;">
  <i class="fa-solid fa-cart-shopping"></i> Add to Cart
</button>

<!-- Success Button -->
<button class="btn btn-success" style="font-weight: 700; padding: 10px 20px;">
  <i class="fa-solid fa-check"></i> Confirm Order
</button>
```

### Example 4: Responsive Grid
```html
<!-- 12-column responsive grid -->
<div class="row">
  <!-- Full width on mobile, 6 columns on tablet, 3 columns on desktop -->
  <div class="col-12 col-md-6 col-lg-3">
    <div class="card">
      <!-- Card content -->
    </div>
  </div>
  <!-- Repeat for other items -->
</div>
```

---

## Reusable Patterns

### Pattern 1: Form Validation Setup
```javascript
// Reusable form validation function
function setupFormValidation(formId, rules, messages) {
  var $form = $("#" + formId);
  if ($form.length) {
    $form.validate({
      rules: rules,
      messages: messages,
      errorPlacement: function(error, element) {
        error.addClass('error small');
        element.closest('.form-group').append(error);
      },
      highlight: function(element) {
        $(element).addClass('is-invalid');
      },
      unhighlight: function(element) {
        $(element).removeClass('is-invalid');
      }
    });
  }
}

// Usage:
setupFormValidation('userRegister', {
  userName: { required: true, lettersonly: true },
  email: { required: true, email: true }
}, {
  userName: '👤 Name is required',
  email: '📧 Email is required'
});
```

### Pattern 2: Message Display
```javascript
// Reusable message display
function showMessage(type, message) {
  var alertClass = type === 'success' ? 'alert-success' : 'alert-danger';
  var icon = type === 'success' ? '✅' : '❌';
  
  var alertHtml = '<div class="alert ' + alertClass + ' alert-dismissible fade show" role="alert">' +
    icon + ' ' + message +
    '<button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>' +
    '</div>';
  
  $('body').prepend(alertHtml);
  
  setTimeout(function() {
    $('.alert').fadeOut('slow', function() {
      $(this).remove();
    });
  }, 3000);
}

// Usage:
showMessage('success', 'Product added to cart!');
showMessage('error', 'Please fill all required fields');
```

### Pattern 3: Smooth Scroll
```javascript
// Reusable smooth scroll function
function smoothScroll(selector) {
  var $element = $(selector);
  if($element.length) {
    $('html, body').stop().animate({
      scrollTop: $element.offset().top - 100
    }, 1000);
  }
}

// Usage:
smoothScroll('#products');
```

### Pattern 4: Image Preview
```javascript
// Reusable image preview function
function setupImagePreview(inputId, previewId) {
  $('#' + inputId).on('change', function() {
    var file = this.files[0];
    if (file) {
      var reader = new FileReader();
      reader.onload = function(e) {
        var preview = '<img src="' + e.target.result + '" alt="Preview" style="max-width: 100px; margin-top: 10px; border-radius: 8px;">';
        $('#' + previewId).html(preview);
      };
      reader.readAsDataURL(file);
    }
  });
}

// Usage:
setupImagePreview('profileImage', 'imagePreview');
```

---

## Performance Tips

### ✅ DO: Minimize Repaints and Reflows
```javascript
// Good - Single DOM manipulation
var html = '';
for(var i = 0; i < items.length; i++) {
  html += '<li>' + items[i] + '</li>';
}
$('#list').html(html);

// Bad - Multiple DOM manipulations
for(var i = 0; i < items.length; i++) {
  $('#list').append('<li>' + items[i] + '</li>');
}
```

### ✅ DO: Use Hardware Acceleration
```css
/* Good - GPU accelerated */
.element:hover {
  transform: translateY(-2px);
  /* Use transform instead of top/left */
}

.animation {
  animation: slide 0.3s ease;
  /* Will-change hints browser to optimize */
  will-change: transform;
}
```

### ✅ DO: Lazy Load Images
```html
<!-- Good - Lazy loading -->
<img src="placeholder.jpg" data-src="actual-image.jpg" alt="Product" loading="lazy">
```

---

## Testing Checklist

- [ ] CSS validates without errors
- [ ] JavaScript works without console errors
- [ ] HTML is semantically correct
- [ ] All links work
- [ ] Forms validate properly
- [ ] Responsive design works on mobile/tablet/desktop
- [ ] Cross-browser compatibility tested
- [ ] Performance acceptable
- [ ] Accessibility standards met

---

## Common Mistakes to Avoid

1. ❌ Not testing on mobile devices
2. ❌ Forgetting alt text on images
3. ❌ Mixing inline styles with CSS classes
4. ❌ Not using proper form labels
5. ❌ Ignoring browser console warnings
6. ❌ Not caching jQuery selectors
7. ❌ Hard-coding colors instead of using variables
8. ❌ Forgetting error handling in forms
9. ❌ Not optimizing images
10. ❌ Ignoring accessibility standards

---

## Resources for Learning

- [MDN Web Docs](https://developer.mozilla.org/)
- [CSS-Tricks](https://css-tricks.com/)
- [Web Accessibility Guidelines](https://www.w3.org/WAI/)
- [Bootstrap Documentation](https://getbootstrap.com/)
- [jQuery Documentation](https://jquery.com/)

---

Happy coding! Remember: **Write clean, maintainable, and accessible code!** 🚀
