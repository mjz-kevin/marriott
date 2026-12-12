# Testing Mobile Key Flow

This document outlines the end-to-end testing flow for Mobile Key functionality, including supported properties, contacts, and step-by-step instructions.

## Overview

The Mobile Key testing flow consists of four main stages:

```
Book a Stay → Check In → In Stay → Mobile Key Screen
```

---

## Stage 1: Book a Stay

### Booking Guidelines
- Book a **single night stay** unless a specific use case requires otherwise (multi-day, key replacement, etc.)
- Book through the **standard iOS app** at specific supported property codes
- **Note**: Booking via Android app automatically binds the device ID to the reservation before check-in

### Supported Properties

> **Warning**: These properties can change. Verify before testing.

#### STG1 (ACRS)
| Property Code | Vendor | Property Name |
|---------------|--------|---------------|
| **YULAP** | Ving | Courtyard by Marriott Montreal Airport |
| **ISPJJ** | Onity | Fairfield Inn by Marriott New York JFK Airport |
| **BZNAR** | Saflok | AC Hotel by Marriott Bozeman Downtown |
| **YYZAP** | Saflok | Courtyard by Marriott Toronto Airport |

#### TST1 (ACRS)
| Property Code | Vendor | Property Name |
|---------------|--------|---------------|
| **CHIAP** | Onity | Marriott Chicago O'Hare |
| **MIAON** | Saflok | Moxy Miami Wynwood |
| **BMIMC** | Ving | Bloomington Normal Marriott Hotel & Convention Center |

#### TST1 (MARSHA)
| Property Code | Vendor | Property Name |
|---------------|--------|---------------|
| **CAEFN** | Onity | Fairfield Inn by Marriott Columbia Northwest/Harbison |
| **HNLLC** | Saflok | Royal Hawaiian Luxury Resort Collection Waikiki |
| **HNLWS** | Ving | Sheraton Waikiki Beach Resort |

---

## Stage 2: Check In

### Check-In Process
1. Once eligible, check in to the stay
2. **Optional**: You can opt in to mobile key either:
   - During initial check-in, OR
   - After check-in once you are "In Stay"

### Important Note
The stay **should** automatically become check-in eligible via a nightly sync process done by the PMS team. Unfortunately, this is not always the case.

**If it is after 4pm property time and the stay is still not allowing check-in**, reach out to the PMS contacts:

#### PMS Contacts
- Hrishikesh Joshi
- Sribatsa Samal

---

## Stage 3: In Stay

### Moving to In Stay Status
After checking in, you will need to reach out to QA contacts to request moving your reservation to "In Stay" status.

#### QA Contacts
- Manik Munugala
- Aparna Kodavatiganti

### Information Required for QA
Provide the following when contacting QA:

| Field | Description |
|-------|-------------|
| Property Code | e.g., YULAP, ISPJJ, BZNAR |
| Confirmation Number | Your reservation confirmation number |
| Mobile Key Requested at Check-In? | Yes or No |
| Room Needed | Tied to the test lock (should be written on the lock itself) |

> **Note**: Room number may not necessarily be changeable but good to confirm.

### Mobile Key Delivery

When contacting QA, confirm whether you requested a mobile key as part of check-in or not.

#### If Key Requested During Check-In:
- Ask QA to also deliver the mobile key now

#### If Key NOT Requested During Check-In:
1. Wait for trip status to update to "In Stay"
2. Request mobile key on the trips detail screen
3. Ask QA to now deliver the mobile key

---

## Stage 4: Mobile Key Screen

### Unlock Flow
Once a mobile key is delivered, accessing the key screen will automatically start the unlock flow:

1. **Scan** for any locks in range
2. **Automatically attempt to unlock** the first lock it finds
3. **Notify** based on result:
   - Success notification
   - Unlock failure or timeout notification
   - Scan failure notification (no lock found within timeout period)

---

## Mobile Key Eligibility Requirements

### Mobile Key Opt-In Visibility

For the mobile key opt-in option to be **visible**, the following data is required:

#### Trips Data Required
- Confirmation Number
- Property Code
- Arrival Date
- Property Lock Vendor ID

#### State Checks
- Property Supports Mobile Key
- User Account Flagged (Currently hard coded `false`)
- Not Already Opted-In/Requested
- Lock Vendor Plugin Supported

### Mobile Key Opt-In Eligibility

For the user to be **eligible** to opt-in, the following requirements must be met:

#### Account/Device Requirements
- Bluetooth Authorized
- Bluetooth Enabled
- Passcode Enabled
- Account 2FA Enabled

---

## Flow Diagrams

### Key Requested During Check-In

```
┌─────────────────────┐     ┌─────────────────────┐     ┌─────────────────────┐
│ Mobile Key Opt-In   │────▶│ Mobile Key Opt-In   │────▶│ Verify Device       │
│ Visible?            │     │ Eligible?           │     │ Registration        │
└─────────────────────┘     └─────────────────────┘     └──────────┬──────────┘
                                                                   │
                                                                   ▼
                                                        ┌─────────────────────┐
                                                        │ Check-In            │
                                                        │ (keyRequested=true) │
                                                        └─────────────────────┘
                                                                   │
                                          ┌────────────────────────┴────────────────────────┐
                                          ▼                                                 ▼
                               ┌─────────────────────┐                           ┌─────────────────────┐
                               │ Success             │                           │ Device Registration │
                               │ Key Delivered       │                           │ Failure             │
                               └─────────────────────┘                           └─────────────────────┘
```

### Key NOT Requested During Check-In

```
┌─────────────────────┐     ┌─────────────────────┐     ┌─────────────────────┐
│ Mobile Key Opt-In   │────▶│ Mobile Key Opt-In   │────▶│ Verify Device       │
│ Visible?            │     │ Eligible?           │     │ Registration        │
└─────────────────────┘     └─────────────────────┘     └──────────┬──────────┘
                                                                   │
                                                                   ▼
                                                        ┌─────────────────────┐
                                                        │ Check-In            │
                                                        │ (keyRequested=false)│
                                                        └──────────┬──────────┘
                                                                   │
                                                                   ▼
                                                        ┌─────────────────────┐
                                                        │ In-Stay Key Request │
                                                        └──────────┬──────────┘
                                                                   │
                                                                   ▼
                                                        ┌─────────────────────┐
                                                        │ Create Digital Key  │
                                                        └─────────────────────┘
```

---

## Testing Checklist

### Pre-Test Setup
- [ ] Identify test property and vendor (Ving, Onity, or Saflok)
- [ ] Confirm test lock room number with QA
- [ ] Ensure device meets all requirements (Bluetooth, Passcode, 2FA)

### Booking Phase
- [ ] Book single night stay at supported property
- [ ] Note confirmation number

### Check-In Phase
- [ ] Wait for check-in eligibility (or contact PMS if after 4pm property time)
- [ ] Check in via iOS app
- [ ] Decide: Request mobile key during check-in or after?

### In Stay Phase
- [ ] Contact QA to move reservation to "In Stay"
- [ ] Provide: Property Code, Confirmation Number, Key Requested status, Room Number
- [ ] If key not requested at check-in: Request mobile key from trips detail screen
- [ ] Confirm key delivery with QA

### Mobile Key Testing
- [ ] Navigate to Mobile Key screen
- [ ] Verify BLE scan starts automatically
- [ ] Approach test lock within range
- [ ] Verify unlock attempt
- [ ] Document result (success/failure/timeout)

---

## Troubleshooting

| Issue | Solution |
|-------|----------|
| Stay not check-in eligible after 4pm | Contact PMS team |
| Mobile key opt-in not visible | Verify trips data and state checks |
| Mobile key opt-in not eligible | Check Bluetooth, Passcode, and 2FA settings |
| Device registration failure | Retry registration or contact QA |
| Unlock times out | Ensure within BLE range of lock, check lock battery |
| No locks found during scan | Verify correct room, check lock is powered on |
