# My Personal Project

## Retail Inventory Application  

### Purpose  
This application is designed for retail businesses such as grocery stores, online sellers (e.g., Amazon, Walmart, TikTok Shop), pharmacies, supplier stores, and warehouses.  

Its main goals are to:  
- Ensure ***first-in, first-out (FIFO)*** inventory management.  
- Track product expiration dates, especially for items *close to expiry*.  
- Provide historical data on **revenue, sales, and customers**.  
- Support regulatory needs such as managing ***lot numbers*** for recalls in the pharmacy industry.  

### Users  
- **Staff**: Record incoming stock, track inventory, and process sales for customers.  
- **Managers/Owners**: Access analytics, including *sales performance*, *expiration trends*, *stock quantities*, and ***customer loyalty data*** across different stores.  

### Motivation  
Having worked in a pharmacy, I recognized the importance of an inventory application that tracks both **expiration dates** and ***lot numbers***, which is critical in case of product recalls as required by regulations.  

Nowadays, many people starting small businesses on platforms like Amazon, Walmart, or TikTok Shop rely on *basic tools such as paper or Excel* to manage stock and finances. These methods have several disadvantages:  
- ***Error-prone*** and difficult to update in real time.  
- **Limited visibility** into expiration risks and customer trends.  
- *Inefficient* for growing businesses that require scalability and compliance.  

This project aims to solve these problems by providing a ***user-friendly, scalable inventory management system*** for modern retailers.  


### User Stories  

- As a *staff member*, I want to be able to **add items** (with ID, name, category, quantity, lot, expiration date, purchase price, and sell price) so that inventory is updated correctly.  
- As a *staff member*, I want to be able to **sell an item with the latest expiration date** so that FIFO (first-in, first-out) is respected.  
- As a *manager*, I want to be able to **get a list of top loyal customers** so that I can improve customer retention strategies.  
- As a *manager*, I want to be able to **get a list of items in the store** so that I have full visibility of stock.  
- As a *manager*, I want to be able to **get a list of expried items in the store** so that I have full visibility of stock. 
- As a *manager*, I want to be able to **get a list of nearly items in the store (within 3 months)** so that I have full visibility of stock. 
- As a *manager*, I want to be able to **view revenue by date, week, and month** so that I can analyze business performance.  
- As a *manager*, I want to be able to **transfer stock between stores** (when managing more than one store) so that inventory is balanced efficiently.  
- As a *manager*. I want to be able to **create and apply promotions** to all items that meet specific conditions (such as category, price range, or expiration date),
- As a user, I want to be able **save** all of information related to my stores.
- As a user, I want to be able to **load** all of informatrion related to my stores.

# Instructions for End User
## How to Choose the Store

- **Choose a store**  
  - Click on the tab of the store you want to work with.

- **Add a new store**  
  1. Click the **`+`** tab.  
  2. Enter the **Store ID** and **Store Name** in the form.  
  3. Click **Add** (or the corresponding button).

- **Duplicate ID warning**  
  - If the entered Store ID **already exists**,  
    a warning popup will appear telling you that the ID is already in use.
---

The Vendr application includes **six main features**: Sell, Restock, Transaction History, Customer, Promotion, and Inventory. This guide explains how to use each feature.

---

## 1. Sell

This feature allows you to process customer purchases.

### Steps:
1. Enter the customer's **phone number**.
2. Click the **`search` icon button**.
   - If the customer does *not* exist, create a new one by entering their **name**, **phone**, and **email**.
3. Enter the **item ID** and **quantity**, then click the **`+` button** to add the item to the order.
4. Repeat the step above to add additional items.
5. Click **`Pay`** to complete the order.

### Notes:
- A pop-up window will appear when a sale is successful.
- Pop-ups also appear for invalid input or if an item cannot be found.

---

## 2. Restock

Use this feature to add stock to existing items or create new items.

### Steps:
1. Enter the **item ID**.
2. If the item already exists, enter:
   - Expiration date  
   - Quantity  
3. If the item does *not* exist, enter:
   - Name  
   - Category  
   - Price  
   - Cost  
   - Expiration date  
   - Quantity  
4. Click the **`+` button** to add the stock.

---

## 3. Transaction History

This feature displays a list of transactions within a date range.

### Steps:
1. Enter the **start date** and **end date** in the format **YYYY-MM-DD**.
2. Click the **search icon button**.
3. View the transactions within the selected date range.

---

## 4. Customer

This feature allows you to view a customer's transaction history.

### Steps:
1. Enter the customer's **phone number**.
2. View all recorded transactions for that customer.

---

## 5. Promotion

This feature displays current store promotions and allows you to create new ones.

### Viewing Promotions:
- The page shows a curremt store promotion.

### Creating a New Promotion:
1. Enter the **start date** and **end date**.
2. Enter the **discount** (e.g., `0.2` for 20% off).
3. Choose the **promotion type** from the dropdown menu:
   - **Price** → enter minimum and maximum price range  
   - **Category** → enter the category name  
   - **ID** → enter the specific item ID  
   - **Best Buy** → enter the number of months before expiration  
4. Click **`Apply`** to create the promotion.

---

## 6. Inventory

This feature shows the list of all items in the store.

### Additional Options:
- To show only expired items, click the **"Expired" button**.
- To show items that expire within a number of months, enter the number of months and click **"Best Before"**.
- To transfer stock to another store:
  1. Enter the **store ID**.
  2. Enter the **item ID** and **quantity**.
  3. Click **"Transfer"**.

---

## Visual Components

You can see the application's visual components in the **search icon button** and the **add `+` button**.  
Additionally, the application uses **pop-up windows** for success messages, errors, and missing-item alerts.

---

## Automatic Save & Load

The application **automatically saves data when closing** and **automatically loads data when starting**, so the user does not need to manage files manually.

---
# Phase 4: Task 2

Below is the EventLog output generated during different actions in the application.

1. **When the application starts**
    ```
    Wed Nov 26 21:15:31 PST 2025
    Event log cleared.
    ```

2. **When an item was sold**
    ```
    Wed Nov 26 21:15:42 PST 2025
    Item 101–KitKat Bar was sold at hMart with a quantity of 1.
    ```

3. **When a new transaction was generated and recorded**
    ```
    Wed Nov 26 21:15:42 PST 2025
    A new transaction #17 has been recorded at hMart.
    ```

4. **When an item was added**
    ```
    Wed Nov 26 21:15:55 PST 2025
    Item 101–KitKat Bar was added to the store hMart with a quantity of 5.
    ```

5. **When a new promotion was applied**
    ```
    Wed Nov 26 21:16:27 PST 2025
    The new promotion has been applied.
    ```

[UML design diagram](UML_Design_Diagram.pdf)

## Improvement

To enhance the system's structure, flexibility, and scalability, I plan to introduce several important refactoring steps.

### 1. Apply the Observer Pattern to Store and Customer

I would like to refactor the **Store** and **Customer** relationship using the **Observer Pattern**.  
In this design:

- The **Store (or Inventory Manager)** will act as the **Subject**.
- Each **Customer** will act as an **Observer**.
- When a **product recall** occurs, the store will automatically notify all customers who are subscribed to receive alerts.
  
This allows the system to:
- Send notifications automatically without manually calling customer classes
- Improve maintainability and reduce tight coupling

### 2. Add Customer Categories for Exclusive Benefits

I also want to classify customers into different levels to enhance personalization and provide more tailored services.  
The new customer types include:

- **Walk-in Customer** – basic customer, may not receive recall notifications
- **Silver Customer** – receives recall notifications
- **Gold Customer** – receives notifications plus additional perks
- **Platinum Customer** – highest tier, receives priority notifications and exclusive benefits

This separation of customer tiers will allow the system to:
- Offer different benefits based on membership level  
- Customize notification behavior  
- Add loyalty features in the future  
- Improve user experience and marketing strategies  

### 3. Refactor the Store into Multiple Manager Components

To improve modularity and follow the **Single Responsibility Principle**, I want to refactor the Store into separate managers:

- **Inventory Manager**  
  - Manages product stock  
  - Handles product recalls and notifications (Observer Pattern)  
  - Tracks incoming and outgoing products  

- **Financial Manager**  
  - Manages payments, refunds, and revenue  
  - Tracks transactions and financial reports  
  - Helps maintain clean separation of financial logic  

- **Analytics Manager**  
  - Generates sales and inventory reports  
  - Performs data analysis and trend prediction  
  - Supports future decision-making features  

By splitting the Store into these managers, the system becomes easier to maintain, extend, and test.  
This also prepares the architecture for future enhancements such as dashboards, reporting tools, and automated insights.



