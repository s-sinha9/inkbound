# Inkbound Angular storefront

Angular 19 standalone frontend with catalogue, sign-in/register, cart and orders screens. REST is used for now; GraphQL is deliberately deferred.

## Run locally
```bash
cd frontend
npm install
npm start
```
Open http://localhost:4200. Local API origins are configured in app.component.ts: auth 8080, product 8081, order 8082, cart 8083.

## Existing API contract and gaps

| UI capability | Existing endpoint | Contract / observation |
|---|---|---|
| Register | POST :8080/customers | JSON {name,email,password}; returns customer id/name/email. |
| Login | POST :8080/auth/login | JSON {username,password}; returns {token}. JWT claims include sub, userId, role, exp. |
| Catalogue | GET :8081/products?page=&size=&sort= | Spring Page of {id,name,price,category,description}. |
| Category | GET :8081/products/category/{category} | Returns List, unlike the paged catalogue. UI supports both response shapes. |
| Search | GET :8081/products/search?keyword=&page=&size= | Product service Page response. |
| Cart read | GET :8083/cart | Requires X-Customer-Id; response contains cartId, customerId, status, items[{productId,quantity}]. UI hydrates product details using Product Service GET /products/{id}. |
| Cart write | POST :8083/cart/items {productId,quantity}; PUT :8083/cart/items/{productId} {quantity}; DELETE :8083/cart/items/{productId} | All require X-Customer-Id. |
| Checkout | POST :8082/me/orders | Creates PAYMENT_PENDING order using current cart. No payment integration exists. |
| Orders | GET :8082/me/orders?page=&size=&sort=createdAt,desc; PATCH :8082/me/orders/{orderId}/cancel | Requires X-Customer-Id. Cancel only allowed while PAYMENT_PENDING. |

## Backend work required for reliable integration

1. **CORS is not configured in the inspected backend sources.** Allow the Angular dev origin http://localhost:4200 (and deployed UI origin), headers Authorization, Content-Type, X-Customer-Id, and methods GET/POST/PUT/PATCH/DELETE/OPTIONS. Prefer configuring this once at the API gateway.
2. **Identity propagation is a security requirement.** Cart and Order currently depend on X-Customer-Id. The UI extracts userId from the signed-in JWT to populate this existing header, but a browser-supplied identity header is not trustworthy. Gateway must validate the JWT and overwrite X-Customer-Id from the verified userId claim, or each service must validate JWT and derive the customer id itself. Never trust the raw client header.
3. **Gateway / single API origin:** once available, route auth/customer, product, cart and order paths through the gateway and change API constants in app.component.ts. Current direct localhost ports are for local integration only.
4. **Cart response efficiency (recommended):** cart currently returns only product IDs and quantities. The frontend makes one Product Service lookup per cart line. Enrich cart items with product name/price/category or provide a batch product lookup endpoint to avoid N+1 browser requests.
5. **Product imagery and inventory (optional):** no image URL or stock/availability fields exist in ProductResponse. The UI uses neutral category artwork; add imageUrl and stock/availability if actual product imagery and stock-aware cart controls are desired.
6. **Checkout completeness (later scope):** no address, shipping, tax, payment-intent/payment-status or confirmation endpoint exists. Current checkout creates PAYMENT_PENDING only. Do not present this as a paid order.
7. **Pagination consistency (recommended):** category listing returns List while search/all-products return Page. Standardize category to Page when convenient.

No GraphQL client or schema is included; the UI remains REST-backed until the GraphQL layer is implemented.