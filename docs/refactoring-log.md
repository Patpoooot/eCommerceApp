# Refactoring log

## Maven structure and original test baseline

| Files added or changed | Before | Improvement |
| --- | --- | --- |
| Added [originale/pom.xml](../originale/pom.xml) and moved the original Java sources under `originale/src/main/java`. | The original application used a flat Java source tree with no independent Maven test entry point. | Maven discovers the existing packages and runs the baseline suite with JUnit. |
| Configured [refactored/pom.xml](../refactored/pom.xml) and organized its sources and tests under Maven's standard directories. | The two versions needed their own build and test setup. | Each module now builds from its own POM. The refactored module uses Java 17, JUnit Jupiter and a pinned test runner. |
| Added the [originale test suite](../originale/src/test/java), including [TestInput.java](../originale/src/test/java/support/TestInput.java). | There was no repeatable baseline for the cart, checkout or missing-input scenarios. Legacy scanners created inside application classes made scripted input awkward. | The suite checks authentication, administration, cart pricing, search and filters, ratings, promotions, payment, orders and collection utilities. The helper temporarily replaces a scanner and restores it after a test. |
| Added [the Java CI workflow](../.github/workflows/ci.yml). | Build verification depended on running Maven locally. | Pushes and pull requests trigger `mvn --batch-mode clean verify` in `refactored` on Java 17 and upload the resulting JAR as a build artifact. |

## Cart pricing and quantity rules

| Before | Principle or defect | After |
| --- | --- | --- |
| Incrementing a line added one unit's price even when several units were requested. Decrementing used the remaining quantity in the price calculation. | Arithmetic defect | Both operations apply the price of the units added or removed. At 90 per unit, adding 3 units to a line of 1 gives 360, and removing 1 from 4 gives 270. |
| Negative quantities and excessive removals could change quantities and totals. | Missing input validation | The cart requires positive additions. Cart lines reject negative initial quantities and invalid increments or decrements before mutation. Removing every unit is allowed and removes the entry. |
| Two individually valid requests could exceed stock together. For example, two additions of 6 passed against stock of 10. | Stock rule checked at the wrong boundary | `Cart.addToCart(...)` checks the existing quantity plus the request against stock. `increaseQuantity(...)` reuses this rule. |
| A wrong line total could leave money in an empty cart after removal. | Inconsistent derived state | The corrected line calculations agree with the cart in the repeated-addition scenario. Removing the last entry or clearing the cart sets the total to zero. |
| The cart and each line stored a total and changed it with `+=` and `-=`. The two could disagree. | **DRY** and inconsistent derived state | `Cart` calculates the subtotal and the total from its lines each time. A line keeps the discounted unit price from the moment it entered the cart. |
| A discount overwrote the stored total, so adding or removing items afterwards gave a wrong total. A second discount was multiplied into the first. | **Strategy** and **OCP** | `Cart` is the Strategy context: `getTotalPrice()` applies the current `DiscountStrategy` to the subtotal. A new discount is kept only if it is better. Clearing the cart removes the discount. A new kind of promotion is a new class. |
| A 0% roll compared the offer with an existing discount even when the cart had none. A 15% discount appeared as "15.000001%". | **POLA** | `Customer.applyDiscount()` returns "No discount this time." for a 0% roll and formats discount rates as whole percentages for display. |
| The cart screen printed each line between `&|---|&` rules, and its "Price per unit" was the catalogue price, not the discounted price the cart charges. | **POLA** and a display defect | The cart is one box with numbered lines (the actions select by number), the unit price the cart charges, and the total, or the subtotal and total after a discount. `CartProduct.toString()` returns text. |
| The shopping menu checked stock with its own rule before the cart checked again. | **DRY** | `Cart.validateAddition(...)` is the only rule. The menu calls it before asking for confirmation, so a rejected addition is never confirmed. |

**Verification.** [CartProductTest.java](../refactored/src/test/java/features/shoppingCart/CartProductTest.java) checks quantity and line-price boundaries. [CartTest.java](../refactored/src/test/java/features/shoppingCart/CartTest.java) checks cumulative stock, cart totals, exact-stock additions, state preservation after invalid operations, and the discount kept through later edits. [DiscountStrategyTest.java](../refactored/src/test/java/features/promotions/DiscountStrategyTest.java) checks each rate, including 0 and 1, and rejects rates outside that range. [CustomerTest.java](../refactored/src/test/java/features/userAuth/CustomerTest.java) checks the discount messages.

## Console menus and account responsibilities

| Before | Principle or smell | Files added or changed and the result |
| --- | --- | --- |
| `Cart.cartMenu()` and its handlers read numbers, displayed prompts and changed the cart. | **SRP** and mixed responsibilities | Added [CartMenu.java](../refactored/src/main/java/features/console/menu/CartMenu.java). The menu reads input and reports results. `Cart` exposes quantity and removal operations plus `entryCount()`, `productIdAt()` and `items()`. The new list protects its structure from caller edits. |
| `Customer` owned the cart screen, shopping choices and similar add-to-cart prompts across two selection paths. | **SRP** and **DRY** | Added [CustomerMenu.java](../refactored/src/main/java/features/console/menu/CustomerMenu.java) and moved shopping and cart interaction out of [Customer.java](../refactored/src/main/java/features/userAuth/Customer.java). Both product-selection paths now use the same quantity and confirmation workflow. The cart still enforces the stock rule. |
| `Customer` still held navigation, the welcome menu, order history, rating and discount prompts. Navigation tracked flags that decided nothing. | **SRP** and **KISS** | These screens moved to `CustomerMenu`, and navigation is one loop. `Customer` keeps the cart, the history, `applyDiscount(...)` and `rate(...)`. The 1–4 star rule is `Rating.isValidStars(...)`. |
| `Admin` contained account data, dashboard navigation, user moderation and product management. Navigation tracked results and flags that did not determine the next action. | **SRP**, cohesion and **KISS** | Added [AdminMenu.java](../refactored/src/main/java/features/console/menu/AdminMenu.java), [UserModerationMenu.java](../refactored/src/main/java/features/console/menu/UserModerationMenu.java) and [ProductManagementMenu.java](../refactored/src/main/java/features/console/menu/ProductManagementMenu.java). [Admin.java](../refactored/src/main/java/features/userAuth/Admin.java) keeps account data only; `LoginMenu` opens `AdminMenu` directly. Navigation dispatches to a focused screen and returns to Welcome when the submenu exits. |
| `Auth`, `User`, `Customer` and `Admin` each opened their own scanner on `System.in`. One scanner could keep input meant for another, and login could not be tested. | **DIP** and input ownership | [App.java](../refactored/src/main/java/App.java) creates the only scanner and passes it down. `Product` opened a second one for editing, so its prompts could not read the menu's input; they moved to `ProductManagementMenu`. No model class opens a scanner now. |
| `User` implemented `Collectable` only to show the change-username or password prompt. | **ISP** and **SRP** | The prompt moved to `CustomerMenu.showAccountSettings()`. `User` keeps account data only. |
| `Product` implemented `Collectable` only to show its edit prompt. | **ISP** and **SRP** | The prompt moved to `ProductManagementMenu.editProduct(...)`, which calls the setters. Nothing implemented `Collectable` any more, so it was deleted. |
| Registration checked that a username was free, but renaming did not. Taking another account's name locked that account out. | **DRY** and correctness | `Auth.changeUsername(...)` uses the same check as registration. Account settings call it and refuse a taken name. |
| `App.main` used a failed login (`-1`) as a list index. A catch-all printed "Error …" and looped forever when the input ended. | Correctness and **POLA** | Added [LoginMenu.java](../refactored/src/main/java/features/console/menu/LoginMenu.java). A failed login returns to the login menu, letters get "Please type a number.", and the program ends with the input. The catch-all is gone. |
| At start-up the login menu waited for a typed line before printing its prompt, so the app looked frozen until Enter was pressed. | **POLA** | `LoginMenu` prints the prompt first. The end of the input still ends the program. |
| Headers showed the internal user ID, screens ran together, options mixed `1.`, `1)` and `1)Text`, and ratings and orders were printed between dashes. | **POLA** and readability | Headers show the name only, each screen starts after a blank line, options read `1) Text`, and prompts are punctuated. [ConsoleBox.java](../refactored/src/main/java/features/console/ConsoleBox.java) draws ratings and orders in a 50-character box centered for an 80-column terminal. `Rating` and `Order` return text and print nothing. |
| Removing a product or banning a user printed nothing, and the user list printed every user's password through `User.toString()`. | **POLA** and information hiding | Removal and bans name what was removed, for example "nikon-911 (ID 5) was removed." Users are listed in two boxes, customers and admins, by ID and name only. `User.toString()` returns the name; the unused `Collection.listCollection()` is gone. |
| Moderation and product management closed after one action and sent the admin back to Welcome, so two actions meant navigating in again. | **POLA** and consistency with the customer menus | Each section stays open until its Go back option, and its menu is shown again after every action. |
| Passwords appeared on screen as they were typed at registration, login and password change. | Security and **DIP** | The menus read passwords through the `PasswordInput` interface. `App` passes [HiddenPasswordInput.java](../refactored/src/main/java/features/console/HiddenPasswordInput.java), which uses `Console.readPassword()`, when a real terminal is attached; with piped input and in tests, passwords are read from the scanner like other lines. |
| `Auth` printed the login and registration prompts and returned a list index, with -1 for every kind of failure. | **SRP** | The prompts moved to `LoginMenu`. `Auth` keeps the account rules and prints nothing: `findUser(...)` returns the user or the reason, unknown username or incorrect password, and `createUser(...)` and `changeUsername(...)` refuse a taken name. |
| `CustomerMenu` held the shopping page, search, filters, add to cart, ratings, order history, cart and account settings (WMC 69). | **SRP**, extract class | [ShoppingMenu.java](../refactored/src/main/java/features/console/menu/ShoppingMenu.java) holds the shopping page, search, filters and add to cart, and [RatingMenu.java](../refactored/src/main/java/features/console/menu/RatingMenu.java) the rating prompts and the ratings view. `CustomerMenu` keeps navigation, the cart, the order history and account settings. The three share the one scanner. |
| `Collection<T>` cast its items to `User` or `Product` in `findUserById(...)` and `findProductById(...)`, and returned -1 when nothing matched. | Information hiding and cohesion | One generic `findFirst(...)` takes the condition from the caller and returns an `Optional`. The casts are gone. |
| Banning a user, or removing or modifying a product, with an unknown ID called `get(-1)` and crashed. | Correctness, validate before acting | `UserModerationMenu` and `ProductManagementMenu` look the ID up first. An unknown ID prints "Nothing was changed." and leaves the lists as they were. |

**Verification.** [CartMenuTest.java](../refactored/src/test/java/features/console/menu/CartMenuTest.java) checks invalid removal, unknown cart item numbers and a zero total after removing the last item. [CustomerMenuTest.java](../refactored/src/test/java/features/console/menu/CustomerMenuTest.java) checks remaining stock, exact limits, cancellation, account settings, navigation and rating from the order history. [AdminMenuTest.java](../refactored/src/test/java/features/console/menu/AdminMenuTest.java) checks the return to Welcome and the repeated product-management options after an unknown category. [UserModerationMenuTest.java](../refactored/src/test/java/features/console/menu/UserModerationMenuTest.java) checks bans and that the user list shows IDs and names but no password. [ProductManagementMenuTest.java](../refactored/src/test/java/features/console/menu/ProductManagementMenuTest.java) checks unknown IDs, removal and editing a price, a label with spaces and an invalid edit choice. [LoginMenuTest.java](../refactored/src/test/java/features/console/menu/LoginMenuTest.java) and [AuthTest.java](../refactored/src/test/java/features/userAuth/AuthTest.java) check failed logins, letters instead of numbers, the end of input, registration, a taken username refused before the password prompt, the admin session and logout. `AuthTest` also checks that a lookup tells an unknown username from a wrong password.

## Product creation, search and filtering

| Before | Principle or smell | After |
| --- | --- | --- |
| The admin creation branch, customer filter choices and concrete-type checks in `FilteredProducts` each encoded the supported categories. | **OCP**, **DRY** and shotgun surgery | `App` registers the console category definitions once. The admin screen uses them for creation, the customer screen reads their filter options, and `FilteredProducts.byCategory(...)` compares category codes. |
| Reading a category through `productCategory()` also printed to the console. | Hidden side effect and the Principle of Least Astonishment (**POLA**) | `categoryCode()` returns the code and `productCategory()` the name; neither prints. Category filtering uses the code. |
| Products were listed with `productInfo()`, which printed straight to the console between dashed lines. The list had no numbers although customers choose by number, no IDs although admins remove and modify by ID, and never showed a camera's brand and lens or a computer's parts. | **POLA** and polymorphism | `Product.details()` returns the lines as text and each category adds its own through `categoryDetails()`. [ProductView.java](../refactored/src/main/java/features/console/ProductView.java) boxes each product: numbered for customers, with its ID for admins. |
| Search matched only the full label and returned one product, so "asus" found nothing. | Usability defect | `SearchProduct.search(...)` returns every product whose label contains the text, ignoring case. The matches are listed numbered, like the full list. |
| Common fields for product creation were passed as separate arguments alongside each category's specific fields. | Long parameter list | `ProductCommonData` groups the label, description, discount, quantity and price at the creation boundary. Definitions read the remaining fields for each category. |
| Filter numbers and category codes could diverge across screens when a category was added. | Information hiding and duplicated configuration | The registry stores a copy of the ordered list, validates codes and option numbers, and reserves 3 and 4 for price and rating. The existing categories keep their options. |

**Verification.** [ProductDetailsTest.java](../refactored/src/test/java/features/productManagement/ProductDetailsTest.java) checks each category's lines, the discounted price, the rating line and that reading details prints nothing. [ProductCategoryDefinitionTest.java](../refactored/src/test/java/features/console/product/ProductCategoryDefinitionTest.java) checks the fields created for computers and cameras. [ProductCategoryRegistryTest.java](../refactored/src/test/java/features/console/product/ProductCategoryRegistryTest.java) checks lookup, ordering, duplicate registration, reserved options and immutability of the list. [SearchProductTest.java](../refactored/src/test/java/features/search/SearchProductTest.java) checks partial and case-insensitive matches and an empty result. [FilteredProductsTest.java](../refactored/src/test/java/features/search/FilteredProductsTest.java) checks category matching and inclusive price and rating bounds.

**Adding a category.** The registry test registers a test-only `PHONE` category and filters by it. A real category needs its product class, with its `categoryDetails()`, and its category definition, registered once in `App`. The creation and filter menus then offer it without changes.

## Checkout stock validation

| Before | Defect | After |
| --- | --- | --- |
| Checkout deducted stock from each product while validating the cart. A later unavailable product or a declined payment could leave quantities reduced despite the failed purchase. | Inventory changed before approval | Checkout validates every cart entry first and deducts inventory only after approval. The regression test adds two products while stock is available, then lowers the second product's stock. Rejection preserves both stock quantities, the cart and history. |

## Checkout payment decision

| Before | Principle or defect | After |
| --- | --- | --- |
| `PaymentCheckout.simulatePaymentValidation()` called the concrete `Payment` class and the random generator directly. Testing an approval or refusal required controlling these dependencies. | Tight coupling and a violation of the **Dependency Inversion Principle (DIP)** | Checkout depends on the small `PaymentGateway` interface. The menu supplies `Payment` and a test can supply a gateway that always approves or refuses. |
| The same checkout method checked stock and implemented the random credit decision. Changes to credit rules required editing checkout. | Mixed responsibilities under the **Single Responsibility Principle (SRP)** | `Payment` owns the card prompts and payment decision. `PaymentCheckout` owns the stock check and completion of the purchase. |
| `collectPaymentInformation()` printed a failure message for missing details and returned `void`. Checkout still ran the credit check and could create an order. | Correctness defect | Missing details produce a refusal before the credit check. Refusal preserves stock, the cart and order history. |
| The checkout prompt and the card prompts each opened a scanner on `System.in`. | Shared input ownership | Both operations read through the scanner already used by `CustomerMenu`. |

**Verification.**

- **Insufficient stock.** The second item is unavailable. Both stock quantities and the cart are preserved, no order is created, and the gateway is skipped.
- **Declined payment.** The gateway receives the payable total once. Stock, the cart and order history are preserved.
- **Approved payment.** The gateway receives the payable total once, inventory decreases by the purchased quantity, one order is recorded, and the cart is cleared.
- **Incomplete card details.** The parameterized test leaves the card number, expiration date or CVV empty. Each case returns refusal before the credit check runs.
- **Customer menu flow.** A scripted checkout with an empty card number returns to the cart menu and preserves purchase state.

## Extracting the checkout service (SRP and Facade)

| Before | Principle or pattern | After |
| --- | --- | --- |
| Changing the confirmation prompt or the purchase rules required editing `PaymentCheckout.paymentMenu()`. | **SRP** and **Extract Class** | The menu owns the console interaction. The service owns the purchase rules. |
| The menu coordinated stock checks, payment, inventory updates and order recording. | **Facade** | The menu calls `checkout(cart, customer)` once. The service validates all cart entries, requests payment and, on approval, deducts stock, records the order and clears the cart. |

**Verification.**

- **Service outcomes.** An empty cart returns `EMPTY_CART` before payment. If the second product is unavailable, the service returns `INSUFFICIENT_STOCK` with its label and preserves both stock quantities. A declined payment preserves the cart and history. An approved payment records one order and clears the cart.
- **Menu behavior.** [CustomerMenuTest.java](../refactored/src/test/java/features/console/menu/CustomerMenuTest.java) checks that an empty cart skips the card prompts and that a missing card number returns the customer to the cart with the purchase state preserved.

## Order history

| Before | Principle or defect | After |
| --- | --- | --- |
| An order copied each cart line as a new `CartProduct`, which recalculated the price from the catalogue and kept a live product reference. After a price rise the order showed 300 for a purchase that charged 200, and renaming the product rewrote past orders. | Shallow copy and immutability | An order holds immutable `OrderLine` values: product ID, label, the unit price from the cart, quantity and line total. Catalogue edits no longer change a past order. |
| `Order.toString()` appended each `CartProduct`, whose `toString()` printed and returned `""`. The items appeared above the "Order ID" header. | **POLA** | `Order` and `OrderLine` return text and print nothing. The items are listed under the header. |
| The history rated products through the reference stored in the order. | Information hiding | The history finds the product by ID in the catalogue. A product the admin removed is reported as no longer sold and is not rated. |
| `Cart.getCartItems()` returned the cart's own mutable list. | Information hiding | Removed; callers use the read-only `items()`. |

**Verification.** [OrderTest.java](../refactored/src/test/java/features/trasnactionHistory/OrderTest.java) keeps the 3 original order tests and adds catalogue edits after the order, the cart price kept after a price rise, and a description that prints nothing. [CustomerMenuTest.java](../refactored/src/test/java/features/console/menu/CustomerMenuTest.java) checks that a removed product is not offered for rating.

## Empty-input boundary cases

| Before | Defect | After |
| --- | --- | --- |
| A product with no ratings divided by zero, so its average became `NaN`. | Missing boundary case | An unrated product keeps an average of 0. |
| Two empty arrays passed the length check, then failed with an index error. | Missing input validation | Empty arrays are rejected with `IllegalArgumentException` before any access. |

**Verification.** [ProductTest.java](../refactored/src/test/java/features/productManagement/ProductTest.java) and [CustomRandomGeneratorTest.java](../refactored/src/test/java/features/utilityClasses/CustomRandomGeneratorTest.java) are the original tests, ported unchanged. Both cases failed before the fix.

## Complexity metrics

**Measured** with these definitions: cyclomatic complexity CC = decision points + 1, counting `if`, `for`, `while`, `case`, `catch`, `&&`, `||` and `?:`; WMC = the sum of CC over a class's methods. The same script counted `src/main/java` in both modules. Three methods were checked by hand: the original `FilteredProducts.filteredProducts` (14), `CustomerMenu.showShoppingPage` (12 before the extraction below) and the `ProductCategoryRegistry` constructor (9).

| Measure | `originale` | `refactored` |
| --- | ---: | ---: |
| Classes | 20 | 42 |
| Methods | 111 | 200 |
| Total WMC | 278 | 399 |
| Average CC per method | 2.50 | 2.00 |
| Highest CC | 16 (`Customer.customerShoppingPage`) | 9 (`ProductCategoryRegistry` constructor) |
| Methods above the warning level (CC > 10) | 2 | 0 |

| Class before | WMC (methods) | Classes after | WMC (methods) |
| --- | ---: | --- | ---: |
| `Customer` | 72 (14) | `Customer`, `CustomerMenu`, `ShoppingMenu`, `RatingMenu`, `CartMenu` | 7 (5), 31 (9), 27 (7), 13 (4), 15 (7) |
| `Admin` | 31 (6) | `Admin`, `AdminMenu`, `UserModerationMenu`, `ProductManagementMenu` | 1 (1), 13 (4), 13 (5), 24 (8) |
| `Product` | 26 (18), highest CC 7 | `Product` | 24 (19), highest CC 3 |
| `FilteredProducts` | 14 (1) | `FilteredProducts` | 11 (3) |
| `PaymentCheckout` | 7 (2) | `PaymentCheckout`, `CheckoutService` | 5 (1), 7 (2) |
| `App` | 5 (1) | `App`, `LoginMenu`, `Auth` | 2 (1), 25 (8), 9 (4) |

**Reading.** Total WMC grows because the refactored code adds checks (stock, quantities, unknown IDs, empty input) and new classes (discount strategies, menus, `OrderLine`, `ConsoleBox`, `ProductView`, the password readers). The complexity of each method falls, and no method passes the warning level. The domain classes are now small: `Customer` went from 72 to 7 and `Admin` from 31 to 1, because the console flow moved into the menus. The largest class is now `CustomerMenu`, at WMC 31.

**Change made during measurement.** `showShoppingPage`, now in `ShoppingMenu`, was the last method above 10 (CC 12). Its menu loop moved into `readShoppingChoice()`, like `showWelcome()`, and the unreachable `default` branch and two unused variables were removed: CC 12 → 7. [CustomerMenuTest.java](../refactored/src/test/java/features/console/menu/CustomerMenuTest.java) checks that an invalid choice asks again.

## Remaining project smells and defects

| Area and files | What remains in the current code | Principle or defect and possible correction |
| --- | --- | --- |
| Roles in `LoginMenu` | Session dispatch assumes admin or customer. | Extensibility. Give role dispatch an explicit mapping when another role is required. |
| The list inside `Collection<T>` | `getCollection()` still returns the mutable list, and about 75 places in the code and tests use it. | Information hiding. Give the collection named operations, such as size and iteration, and stop returning the list. |

## Verified test baseline

| Module | Tests run | Passed | Failed | Errors | Skipped |
| --- | ---: | ---: | ---: | ---: | ---: |
| `originale` | 72 | 45 | 27 | 0 | 0 |
| `refactored` | 167 | 167 | 0 | 0 | 0 |

All 27 original failures now have a passing equivalent in `refactored`.
