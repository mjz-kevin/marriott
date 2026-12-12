# Porting Mechanism

![[Global Feature Porting Process.pdf]]


## 🌐 Global Feature Porting Process (for China Team)

### 🔄 Overview

This process outlines how China Product and Engineering teams evaluate and port global features into the China-specific app.

---

### 🧭 Process Flow

1. **Feature Identification**
    - China identifies a new feature from the global app.
2. **Ticket Creation**
    - China PO writes tickets referencing global implementation as inspiration.
3. **Design Collaboration**
    - PO shares tickets with the Dragon design team.
    - If significant design changes are needed, tickets may be cloned and updated accordingly.
4. **Review of Global Implementation**
    - Check if the feature is already implemented in the global app.
    - Dev team reviews the codebase and queries if available.
5. **Changes Assessment**
    - Determine if design or dev changes are needed.
    - Request a dev spike if complexity is unclear.
6. **Grooming & Estimation**
    - Dev team grooms with POs and provides estimates collaboratively.

---

### 🛠 Dev Analysis Tips

When reviewing a global feature for porting:

- Understand the **UXL domain**.
- Compare **Figma comps** for visual consistency.
- Inspect for key elements:
    - **Strings**, **queries**, **mutations**
    - **ViewModels** and their logic
    - **Tracking/analytics** calls
    - **Localization and copy**
    - **Caching and reload logic**

---

### ❓ Key Questions to Ask

- What dependencies exist?
- What sources the data? (UXL, Target, 3rd party — China compliant?)
- What logic resides in ViewModels?
- How are queries/mutations mapped to views?
- Are there any required tracking or reload behaviors?
