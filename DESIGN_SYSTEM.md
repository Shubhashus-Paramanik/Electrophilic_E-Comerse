# 🎨 Design System Guide - Own Tech Shopping Cart

## Color Palette

### Primary Colors
- **Primary Blue**: `#0d6efd` - Main brand color
  - Gradient Variant: `#0d6efd` → `#0b5ed7`
  - Light Variant: `rgba(13, 110, 253, 0.1)`

- **Warning/Gold**: `#ffc107` - Accent and highlights
  - Gradient Variant: `#ffc107` → `#ffb300`
  - Used for: Badges, CTAs, borders

### Secondary Colors
- **Success Green**: `#198754` - Positive actions
  - Gradient Variant: `#198754` → `#157347`

- **Danger Red**: `#dc3545` - Negative actions/Warnings
  - Gradient Variant: `#dc3545` → `#c82333`

- **Dark**: `#212529` - Text and backgrounds
- **Light**: `#f8f9fa` - Light backgrounds

---

## Typography

### Font Family
- Primary: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif

### Font Sizes & Weights
- **H1**: 2rem, font-weight: 700
- **H2**: 1.8rem, font-weight: 700
- **H3-H6**: font-weight: 700, color: #212529
- **Body**: 1rem, color: #333
- **Small**: 0.9rem
- **Links**: 1rem, font-weight: 500

---

## Spacing System

- Base unit: 1rem (16px)
- Padding: 0.5rem, 1rem, 1.5rem, 2rem, 3rem
- Margin: 0.25rem, 0.5rem, 1rem, 1.5rem, 2rem, 3rem
- Gap (flexbox): 1rem, 1.5rem

---

## Border Radius

- Small buttons: 8px
- Cards: 12px
- Input fields: 8px
- Circles: 50%
- Large containers: 10px

---

## Shadow System

### Small Shadow
```css
box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
```
Usage: Subtle elements

### Medium Shadow
```css
box-shadow: 0 4px 8px rgba(0, 0, 0, 0.15);
```
Usage: Cards, dropdowns

### Large Shadow
```css
box-shadow: 0 8px 16px rgba(0, 0, 0, 0.2);
```
Usage: Modals, hero sections

---

## Transitions & Animations

### Standard Transition
```css
transition: all 0.3s ease-in-out;
```

### Animations
- **fadeInUp**: Fade in with upward movement (0.6s)
- **pulse**: Pulsing opacity (2s infinite)

---

## Component Styles

### Navbar
- Background: Linear gradient (Blue)
- Height: Dynamic with 0.8rem padding
- Bottom border: 3px solid #ffc107
- Box shadow: 0 4px 12px rgba(0, 0, 0, 0.15)

### Buttons
- Padding: 10px 20px
- Border radius: 8px
- Font weight: 600
- Box shadow: Color-specific

**Button States:**
- Normal: Default gradient
- Hover: Darker gradient + increased shadow
- Active: Pressed state

### Cards
- Border: None
- Border radius: 12px
- Background: White
- Transition: Transform on hover (translateY -8px)
- Shadow: Medium shadow

### Forms
- Input border: 2px solid #e9ecef
- Focus border: #ffc107
- Focus background: #fffbf0
- Border radius: 8px
- Padding: 10px 15px

### Dropdowns
- Background: Linear gradient (Light)
- Border: None
- Shadow: Medium shadow
- Transition: Smooth

---

## Responsive Breakpoints

- **Desktop**: 1200px and above
- **Tablet**: 768px - 1199px
- **Mobile**: Below 768px

### Mobile Optimizations
- Font sizes reduced by 10-15%
- Padding/margins adjusted
- Full-width containers
- Stacked layouts

---

## Interactive Elements

### Hover States
```css
.element:hover {
  transform: translateY(-2px);
  box-shadow: Enhanced shadow;
}
```

### Focus States
```css
.input:focus {
  border-color: #ffc107;
  box-shadow: 0 0 0 0.2rem rgba(255, 193, 7, 0.25);
  background-color: #fffbf0;
}
```

### Active States
```css
.nav-link:hover::after {
  width: 100%;
}
```

---

## Icons

### Icon Set
- Font Awesome 7.0.1
- Sizing: 1rem default, 1.5rem headers, 3rem features
- Colors: Inherit from parent or context-specific

### Common Icons Used
- Shopping cart: `fa-cart-shopping`
- User: `fa-user-circle`
- Home: `fa-house`
- Tags: `fa-tag`
- Product: `fa-bag-shopping`
- Phone: `fa-phone`
- Email: `fa-envelope`
- Location: `fa-map-marker-alt`

---

## Footer

- Background: Linear gradient (Dark)
- Top border: 3px solid #ffc107
- Heading color: #ffc107
- Text color: #d0d0d0
- Link hover: Color change to #ffc107

---

## Validation & Feedback

### Error Message
```css
.error {
  color: #dc3545;
  font-weight: 600;
  font-size: 0.9rem;
  margin-top: 0.25rem;
}
```

### Success Message
```css
.success-message {
  color: #198754;
  font-weight: 600;
}
```

### Invalid Input
```css
.form-control.is-invalid {
  border-color: #dc3545;
  box-shadow: 0 0 0 0.2rem rgba(220, 53, 69, 0.25);
}
```

---

## CSS Variables Reference

```css
:root {
  --primary-color: #0d6efd;
  --secondary-color: #ffc107;
  --success-color: #198754;
  --danger-color: #dc3545;
  --warning-color: #ffc107;
  --dark-color: #212529;
  --light-color: #f8f9fa;
  --shadow-sm: 0 2px 4px rgba(0, 0, 0, 0.1);
  --shadow-md: 0 4px 8px rgba(0, 0, 0, 0.15);
  --shadow-lg: 0 8px 16px rgba(0, 0, 0, 0.2);
  --transition: all 0.3s ease-in-out;
}
```

---

## Usage Examples

### Primary Button
```html
<button class="btn btn-primary">Click Me</button>
```

### Card Component
```html
<div class="card card-sh">
  <div class="card-body">
    <h5 class="card-title">Title</h5>
    <p class="card-text">Content</p>
  </div>
</div>
```

### Form Input
```html
<div class="form-group">
  <label class="form-label">Label</label>
  <input type="text" class="form-control" placeholder="Enter text">
</div>
```

---

## Performance Tips

1. **CSS**: Minified in production
2. **Animations**: GPU-accelerated (transform, opacity)
3. **Icons**: Use SVG where possible for smaller files
4. **Fonts**: Web-safe fallbacks used
5. **Images**: Optimized for web
6. **Lazy loading**: Consider for product images

---

## Accessibility Considerations

✅ Proper heading hierarchy (H1 > H2 > H3...)
✅ Color not the only indicator (use icons + text)
✅ Sufficient contrast ratios
✅ ARIA labels for screen readers
✅ Keyboard navigation support
✅ Focus visible states
✅ Alt text for images

---

## Future Enhancements

Potential improvements to consider:
- [ ] Dark mode toggle
- [ ] Custom color picker
- [ ] Advanced animations
- [ ] PWA features
- [ ] Micro-interactions
- [ ] Loading states
- [ ] Toast notifications
- [ ] Skeleton screens
