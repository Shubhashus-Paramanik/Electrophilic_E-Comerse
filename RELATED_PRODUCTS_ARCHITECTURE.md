# 🏗️ Related Products Feature - Architecture & Flow Diagrams

## 1️⃣ System Architecture Diagram

```
┌─────────────────────────────────────────────────────────────────┐
│                      USER BROWSER                               │
│  ┌────────────────────────────────────────────────────────────┐ │
│  │  GET /product/{id}                                         │ │
│  └────────────────────────────────────────────────────────────┘ │
└─────────────────┬──────────────────────────────────────────────┘
                  │
                  ↓
┌─────────────────────────────────────────────────────────────────┐
│                  SPRING BOOT APPLICATION                        │
│  ┌───────────────────────────────────────────────────────────┐ │
│  │              HomeController                              │ │
│  │  ┌─────────────────────────────────────────────────────┐ │ │
│  │  │ @GetMapping("/product/{id}")                        │ │ │
│  │  │  1. Get main product by ID                          │ │ │
│  │  │  2. Get related products (same category)            │ │ │
│  │  │  3. Pass to Model                                   │ │ │
│  │  │  4. Return view_product.html                        │ │ │
│  │  └─────────────────────────────────────────────────────┘ │ │
│  └───────────────────────────────────────────────────────────┘ │
└─────────────────┬──────────────────────────────────────────────┘
                  │
                  ↓
┌─────────────────────────────────────────────────────────────────┐
│                    THYMELEAF TEMPLATING                         │
│  ┌───────────────────────────────────────────────────────────┐ │
│  │ view_product.html                                         │ │
│  │ ┌──────────────────────────────────────────────────────┐ │ │
│  │ │ Section 1: Main Product Details                     │ │ │
│  │ │ - Product image, title, description                 │ │ │
│  │ │ - Price, discount, stock status                     │ │ │
│  │ │ - Add to cart button                                │ │ │
│  │ └──────────────────────────────────────────────────────┘ │ │
│  │ ┌──────────────────────────────────────────────────────┐ │ │
│  │ │ Section 2: Related Products (NEW!)                  │ │ │
│  │ │ - Loop through relatedProducts list                 │ │ │
│  │ │ - Display 6 product cards in responsive grid        │ │ │
│  │ │ - Each card: image, price, badge, buttons           │ │ │
│  │ └──────────────────────────────────────────────────────┘ │ │
│  └───────────────────────────────────────────────────────────┘ │
└─────────────────┬──────────────────────────────────────────────┘
                  │
                  ↓
┌─────────────────────────────────────────────────────────────────┐
│                   CSS STYLING (style.css)                       │
│  ┌───────────────────────────────────────────────────────────┐ │
│  │ ✅ Card hover effects (lift 8px)                          │ │
│  │ ✅ Image zoom on hover (1.05x)                            │ │
│  │ ✅ Enhanced shadow effects                                │ │
│  │ ✅ Responsive grid layout                                 │ │
│  │ ✅ Gradient buttons and styling                           │ │
│  └───────────────────────────────────────────────────────────┘ │
└─────────────────┬──────────────────────────────────────────────┘
                  │
                  ↓
┌─────────────────────────────────────────────────────────────────┐
│                   JavaScript (script.js)                        │
│  ┌───────────────────────────────────────────────────────────┐ │
│  │ ✅ Form validation                                        │ │
│  │ ✅ Success/error messages                                │ │
│  │ ✅ DOM interactions                                       │ │
│  │ ✅ Image preview                                          │ │
│  └───────────────────────────────────────────────────────────┘ │
└─────────────────┬──────────────────────────────────────────────┘
                  │
                  ↓
┌─────────────────────────────────────────────────────────────────┐
│                   HTML RENDERING                                │
│  ┌───────────────────────────────────────────────────────────┐ │
│  │ Desktop Layout:   3 columns × 2 rows = 6 products       │ │
│  │ Tablet Layout:    2 columns × 3 rows = 6 products       │ │
│  │ Mobile Layout:    1 column × 6 rows = 6 products        │ │
│  └───────────────────────────────────────────────────────────┘ │
└─────────────────┬──────────────────────────────────────────────┘
                  │
                  ↓
┌─────────────────────────────────────────────────────────────────┐
│                  BROWSER DISPLAY                                │
│  ┌────────────────────────────────────────────────────────────┐ │
│  │  Main Product Details                                      │ │
│  │  ┌──────────────────────────────────────────────────────┐ │ │
│  │  │ Image  │ Title, Price, Description                  │ │ │
│  │  │        │ Add to Cart Button                          │ │ │
│  │  └──────────────────────────────────────────────────────┘ │ │
│  │                                                            │ │
│  │  Related Products Section (NEW!)                          │ │
│  │  ┌──────────────────────────────────────────────────────┐ │ │
│  │  │ 🔗 Related Products                                  │ │ │
│  │  │ ┌──────┐ ┌──────┐ ┌──────┐                          │ │ │
│  │  │ │Card 1│ │Card 2│ │Card 3│                          │ │ │
│  │  │ └──────┘ └──────┘ └──────┘                          │ │ │
│  │  │ ┌──────┐ ┌──────┐ ┌──────┐                          │ │ │
│  │  │ │Card 4│ │Card 5│ │Card 6│                          │ │ │
│  │  │ └──────┘ └──────┘ └──────┘                          │ │ │
│  │  └──────────────────────────────────────────────────────┘ │ │
│  └────────────────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────────────┘
```

---

## 2️⃣ Data Flow Diagram

```
START: User clicks "View Details" on a product
    │
    ↓
┌─────────────────────────────────────┐
│ Browser sends request               │
│ GET /product/123                    │
└─────────────────────────────────────┘
    │
    ↓
┌─────────────────────────────────────┐
│ HomeController.product() receives   │
│ @PathVariable Long id = 123         │
└─────────────────────────────────────┘
    │
    ↓
┌─────────────────────────────────────┐
│ Query 1: Get Main Product           │
│ productService.getProductById(123)  │
└─────────────────────────────────────┘
    │
    ↓ Product found (id=123, category=Electronics)
    │
┌─────────────────────────────────────┐
│ Add to Model:                       │
│ model.addAttribute("product", prod) │
└─────────────────────────────────────┘
    │
    ↓
┌─────────────────────────────────────────────────────────┐
│ Query 2: Get Related Products (NEW!)                   │
│ productService.getAllActiveProducts("Electronics")     │
│   → Filter out product id=123                          │
│   → Limit to 6 results                                 │
│   → Return List<Product> relatedProducts               │
└─────────────────────────────────────────────────────────┘
    │
    ↓ 6 products found
    │
┌─────────────────────────────────────────────┐
│ Add to Model:                               │
│ model.addAttribute("relatedProducts", list) │
└─────────────────────────────────────────────┘
    │
    ↓
┌─────────────────────────────────────┐
│ Return "view_product" template      │
└─────────────────────────────────────┘
    │
    ↓
┌─────────────────────────────────────────────────────────┐
│ Thymeleaf processes template                           │
│   - Renders main product section                       │
│   - Loops through relatedProducts list                 │
│   - Creates 6 product cards                            │
│   - Applies CSS styling                                │
│   - Adds JavaScript interactivity                       │
└─────────────────────────────────────────────────────────┘
    │
    ↓
┌─────────────────────────────────────┐
│ Browser receives HTML               │
│ Renders page with all sections      │
│ Applies CSS animations              │
│ Loads JavaScript functionality      │
└─────────────────────────────────────┘
    │
    ↓
┌─────────────────────────────────────┐
│ User sees:                          │
│ - Main product details              │
│ - Related products section          │
│ - All interactive elements working  │
└─────────────────────────────────────┘
    │
    ↓ User interacts
    │
    ├─→ Hover over card? → Lift & zoom animation ✨
    │
    ├─→ Click View Details? → Navigate to new product → Loop back to START
    │
    ├─→ Click Add to Cart? → Add to cart or redirect to login
    │
    └─→ Scroll? → Smooth page scroll with content visibility

END: Enhanced shopping experience!
```

---

## 3️⃣ Component Structure Diagram

```
┌──────────────────────────────────────────────────────────────┐
│                    view_product.html                         │
│                      (Main Container)                        │
├──────────────────────────────────────────────────────────────┤
│                                                              │
│  ┌────────────────────────────────────────────────────────┐ │
│  │ Section 1: Main Product Details                        │ │
│  │ ┌──────────────┐  ┌────────────────────────────────┐  │ │
│  │ │              │  │ Title, Description              │  │ │
│  │ │   Product    │  │ Status, Category, Policy        │  │ │
│  │ │    Image     │  │ Price Info                      │  │ │
│  │ │ 330×400px    │  │ [Add to Cart Button]            │  │ │
│  │ │              │  │                                 │  │ │
│  │ └──────────────┘  └────────────────────────────────┘  │ │
│  └────────────────────────────────────────────────────────┘ │
│                                                              │
│  ┌────────────────────────────────────────────────────────┐ │
│  │ Section 2: Related Products (NEW!)                     │ │
│  │                                                        │ │
│  │ Title: 🔗 Related Products                            │ │
│  │                                                        │ │
│  │ Grid: 3 columns (desktop), 2 (tablet), 1 (mobile)   │ │
│  │                                                        │ │
│  │ ┌──────────┐ ┌──────────┐ ┌──────────┐             │ │
│  │ │ Card 1   │ │ Card 2   │ │ Card 3   │             │ │
│  │ │          │ │          │ │          │             │ │
│  │ │┌────────┐│ │┌────────┐│ │┌────────┐│             │ │
│  │ ││ Image  ││ ││ Image  ││ ││ Image  ││             │ │
│  │ ││(hover →││ ││(hover →││ ││(hover →││             │ │
│  │ ││ zoom) ││ ││ zoom) ││ ││ zoom) ││             │ │
│  │ │└────────┘│ │└────────┘│ │└────────┘│             │ │
│  │ │ NEW Badge│ │ NEW Badge│ │ NEW Badge│             │ │
│  │ │Title    │ │Title    │ │Title    │             │ │
│  │ │Desc...  │ │Desc...  │ │Desc...  │             │ │
│  │ │₹999 50% │ │₹799 40% │ │₹1099 30%│             │ │
│  │ │⭐⭐⭐⭐│ │⭐⭐⭐⭐│ │⭐⭐⭐  │             │ │
│  │ │[Details]│ │[Details]│ │[Details]│             │ │
│  │ │[Add Cart]│ │[Add Cart]│ │[Add Cart]│             │ │
│  │ └──────────┘ └──────────┘ └──────────┘             │ │
│  │                                                        │ │
│  │ ┌──────────┐ ┌──────────┐ ┌──────────┐             │ │
│  │ │ Card 4   │ │ Card 5   │ │ Card 6   │             │ │
│  │ │ (Similar │ │ (Similar │ │ (Similar │             │ │
│  │ │  layout) │ │  layout) │ │  layout) │             │ │
│  │ └──────────┘ └──────────┘ └──────────┘             │ │
│  │                                                        │ │
│  └────────────────────────────────────────────────────────┘ │
│                                                              │
└──────────────────────────────────────────────────────────────┘
```

---

## 4️⃣ Product Card Component Detail

```
┌─────────────────────────────────────┐
│  Product Card Component              │
├─────────────────────────────────────┤
│                                     │
│  ┌───────────────────────────────┐ │
│  │ 🆕 NEW  [Image Area]  In Stock│ │ ← Badges
│  │ ┌────────────────────────────┐│ │
│  │ │                            ││ │
│  │ │       Product Image        ││ │ ← Image
│  │ │     (250px height,         ││ │   (scales on
│  │ │    hover scales 1.05x)     ││ │    hover)
│  │ │                            ││ │
│  │ │                            ││ │
│  │ └────────────────────────────┘│ │
│  └───────────────────────────────┘ │
│                                     │
│  Product Title                      │ ← Title
│  Lorem ipsum dolor sit amet...      │ ← Description
│                                     │
│  Price                              │ ← Label
│  ₹ 4,999  ₹ 9,999                 │ ← Prices
│  [50% OFF]                          │ ← Discount
│                                     │
│  ⭐⭐⭐⭐½ (4.5/5)               │ ← Rating
│                                     │
│  ┌─────────────────────────────┐   │
│  │  View Details Button        │   │ ← Primary button
│  │  (Blue gradient)            │   │   (links to product)
│  └─────────────────────────────┘   │
│                                     │
│  ┌─────────────────────────────┐   │
│  │  Add to Cart Button         │   │ ← Action button
│  │  (Green gradient)           │   │   (or disabled if
│  │  (or Out of Stock)          │   │    out of stock)
│  └─────────────────────────────┘   │
│                                     │
└─────────────────────────────────────┘

ANIMATIONS:
- Hover State:
  • Card lifts 8px up (transform: translateY(-8px))
  • Shadow enhances (stronger drop shadow)
  • Image zooms in (transform: scale(1.05))
  • Duration: 0.3s (300ms)
  • Easing: ease-in-out

RESPONSIVE:
- Desktop: width 30% (3 per row)
- Tablet:  width 48% (2 per row)
- Mobile:  width 100% (1 per row)
```

---

## 5️⃣ State Management Flow

```
Initial Load: /product/123
    ↓
┌──────────────────────────────────┐
│ Controller processes request     │
│                                  │
│ Get product 123 from DB          │
│ Get related products from DB     │
│                                  │
│ Add both to Model                │
│ └──────────────────────────────┘
       ↓
┌──────────────────────────────────┐
│ Template renders with data       │
│                                  │
│ Product: {                       │
│   id: 123,                       │
│   title: "Laptop",               │
│   category: "Electronics",       │
│   price: 50000,                  │
│   ...                            │
│ }                                │
│                                  │
│ RelatedProducts: [               │
│   {id: 124, title: "Mouse", ...},│
│   {id: 125, title: "Keyboard"...}│
│   ...6 products total            │
│ ]                                │
│ └──────────────────────────────┘
       ↓
┌──────────────────────────────────┐
│ Browser renders HTML             │
│                                  │
│ Main section rendered            │
│ Related section rendered         │
│ Styles applied                   │
│ JS listeners attached            │
│ └──────────────────────────────┘
       ↓
┌──────────────────────────────────┐
│ User interacts with page         │
│                                  │
│ Hover on card → CSS animation    │
│ Click View → New request to /124 │
│ Click Add → Submit to cart       │
│ └──────────────────────────────┘
```

---

## 6️⃣ Database Query Flow

```
Request: GET /product/123
    │
    ↓
┌──────────────────────────────┐
│ Query 1: Get Main Product    │
│ SELECT * FROM Product        │
│ WHERE id = 123               │
│ AND active = true            │
│                              │
│ Result: 1 Product            │
└──────────────────────────────┘
    │
    ↓ Extract category: "Electronics"
    │
┌──────────────────────────────────────┐
│ Query 2: Get Related Products        │
│ SELECT * FROM Product                │
│ WHERE category = "Electronics"       │
│ AND active = true                    │
│ AND id != 123                        │
│ LIMIT 6                              │
│                                      │
│ Result: Up to 6 Products             │
└──────────────────────────────────────┘
    │
    ↓
┌──────────────────────────────┐
│ Process Results:             │
│ - Stream filter              │
│ - Exclude current product    │
│ - Limit to 6                 │
│ - Convert to List            │
└──────────────────────────────┘
    │
    ↓
┌──────────────────────────────┐
│ Pass to Template:            │
│ Model: {                     │
│   product: Product,          │
│   relatedProducts: List      │
│ }                            │
└──────────────────────────────┘
```

---

## 7️⃣ Responsive Breakpoint Cascade

```
Desktop (≥ 1200px)
┌─────────────────────────────────────────────┐
│ Related Products                            │
│ ┌──────────────┬──────────────┬──────────┐ │
│ │              │              │          │ │
│ │   Product 1  │   Product 2  │Product 3 │ │
│ │              │              │          │ │
│ └──────────────┴──────────────┴──────────┘ │
│ ┌──────────────┬──────────────┬──────────┐ │
│ │              │              │          │ │
│ │   Product 4  │   Product 5  │Product 6 │ │
│ │              │              │          │ │
│ └──────────────┴──────────────┴──────────┘ │
└─────────────────────────────────────────────┘
Grid: col-md-4 (3 columns: 33% width each)

Tablet (768px - 1199px)
┌──────────────────────────────────────┐
│ Related Products                     │
│ ┌──────────────┬──────────────────┐  │
│ │              │                  │  │
│ │   Product 1  │    Product 2     │  │
│ │              │                  │  │
│ └──────────────┴──────────────────┘  │
│ ┌──────────────┬──────────────────┐  │
│ │              │                  │  │
│ │   Product 3  │    Product 4     │  │
│ │              │                  │  │
│ └──────────────┴──────────────────┘  │
│ ┌──────────────┬──────────────────┐  │
│ │              │                  │  │
│ │   Product 5  │    Product 6     │  │
│ │              │                  │  │
│ └──────────────┴──────────────────┘  │
└──────────────────────────────────────┘
Grid: col-sm-6 (2 columns: 50% width each)

Mobile (< 768px)
┌─────────────────┐
│ Related Products│
├─────────────────┤
│   Product 1     │
├─────────────────┤
│   Product 2     │
├─────────────────┤
│   Product 3     │
├─────────────────┤
│   Product 4     │
├─────────────────┤
│   Product 5     │
├─────────────────┤
│   Product 6     │
└─────────────────┘
Grid: col-12 (1 column: 100% width)
```

---

## 8️⃣ Animation Timeline

```
User hovers over product card:

Timeline (0-300ms):
│
├─ 0ms: Hover starts
│   • Card at y=0
│   • Image scale=1.0
│   • Shadow=normal
│
├─ 50ms: Animation begins
│   • transform: translateY(-3px)
│   • transform: scale(1.02)
│   • box-shadow: slight enhancement
│
├─ 150ms: Animation mid-point
│   • transform: translateY(-6px)
│   • transform: scale(1.035)
│   • box-shadow: strong enhancement
│
├─ 300ms: Animation complete ✓
│   • transform: translateY(-8px)
│   • transform: scale(1.05)
│   • box-shadow: full enhancement
│
└─ On unhover: Reverse animation (300ms)
```

---

## 9️⃣ Error Handling Flow

```
User views product page
    │
    ↓
┌────────────────────────────────┐
│ Check if product exists?       │
├────────────────────────────────┤
│ YES → Continue                 │
│ NO → 404 Not Found             │
└────────────────────────────────┘
    │
    ↓
┌────────────────────────────────┐
│ Check if product has category?│
├────────────────────────────────┤
│ YES → Search for related       │
│ NO → Show empty state          │
└────────────────────────────────┘
    │
    ↓
┌────────────────────────────────┐
│ Check if related products exist?
├────────────────────────────────┤
│ YES → Show 6 products          │
│ NO → Show empty message        │
│      "No related products      │
│       available at the moment" │
└────────────────────────────────┘
```

---

## 🔟 Performance Optimization Points

```
Request → Response Flow
│
├─ Caching: Product queries cached by ORM
│
├─ Filtering: Done in Java stream (efficient)
│
├─ Limiting: DB query limited to 6 results
│
├─ Lazy Loading: Only current page data loaded
│
├─ CSS Optimization:
│   • Uses GPU-accelerated transforms
│   • Hardware-accelerated opacity
│   • No layout thrashing
│
├─ Image Optimization:
│   • Images already compressed
│   • Lazy loading ready
│   • Responsive sizing
│
├─ JS Optimization:
│   • Event delegation
│   • Minimal DOM queries
│   • Cached selectors
│
└─ Network:
    • Single page request
    • All data in one response
    • No additional API calls
```

---

**Version**: 1.0  
**Created**: November 11, 2025  
**Status**: ✅ Complete
