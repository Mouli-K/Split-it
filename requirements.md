Role: Senior Full-Stack Mobile Engineer & Backend Architect.

Objective: Develop a high-performance mobile application named "Split-it", a premium-tier Splitwise clone.

Default Currency: Indian Rupees (INR - ₹).

UI Source: Strictly implement the designs and components found in the /stitch directory. Maintain the color palette, typography, and layout spacing defined there.

Backend: Firebase (Firestore for data, Auth for login, Storage for receipts).

Constraint: Optimize for Firebase Free Tier (Spark Plan).

1. Core Group & Expense Management
Group Lifecycle: Implement CRUD for Groups (Create, Read, Update, Delete).

Member Management: Users can add others via Email/Contact search.

Expense Logic:

Split by exact amount, percentage, or shares.

Default Split: Allow users to save a "preferred split" for specific friends.

Simplify Debts: Implement a Network Flow/Heuristic algorithm to minimize the total number of transactions within a group (e.g., if A owes B ₹100 and B owes C ₹100, A pays C ₹100).

2. Premium Features & Analytics
Personal Spending Dashboard: A dedicated Profile Page showing:

Personal info (Name, Avatar, Email).

"Total Balance" across all groups.

"Personal Spending" summary (Total spent this month, independent of group debts).

Expenditure Analytics: A visual "Insights" tab with:

Pie Charts: Spending by category (Food, Travel, Rent, etc.).

Line Graphs: Monthly spending trends.

Group Breakdowns: Which group/friend the user spends most with.

OCR Receipt Scanning: On-device text recognition (to save Firebase costs) to auto-fill expense amounts and items.

3. Database Schema (Firestore)
Organize the data to minimize reads/writes:

users: { uid, name, email, avatar, total_balance, currency: "INR" }

groups: { group_id, name, members: [uid1, uid2], created_at, simplify_debts: bool }

expenses: { id, group_id, paid_by: uid, amount, split_data: map, category, timestamp }

settlements: { id, payer: uid, payee: uid, amount, is_settled: bool, settled_at: timestamp }

4. Storage & Cleanup Logic (Free Tier Optimization)
Auto-Delete Settled Payments: To prevent Firestore storage bloat:

Implement a Client-Side Maintenance Hook: Every time an admin user opens the app, run a background query to find settlements where is_settled == true and settled_at is older than 90 days (3 months).

Action: Delete the settlement records and any associated receipt_url files in Firebase Storage.

5. Execution Instructions
Phase 1: Initialize the app structure using the /stitch UI assets.

Phase 2: Set up Firebase Auth and the Firestore schema with INR as the hardcoded default.

Phase 3: Build the "Simplify Debts" utility and Group CRUD operations.

Phase 4: Develop the Analytics tab using a charting library (e.g., Victory or Recharts) matching the /stitch theme.

Phase 5: Integrate the 3-month cleanup script and finalize the Profile Page.