#  Consent Gate Structure 

The Consent gates are a set of values that are used to determine rules, based on three aspects: First Your Context (what is the action that requires a gate (for example: Join Loyalty Rewards Program, or Reservations)). The Second being the country of origin, after that your current locale (or language selected.)

There are four root elements currently to this structure.

PRECEDENCES - An ordered list of `"country"` and `"locale"` that determines which rule applies.  A `"*"` is a wildcard, hence why the precedences are required. 
APACCOUNTRIES - a grouping of country codes that consolidate down to APAC
CONSENTGROUPS - The rules defined.  This includes the `country`, the `locale` and the `context`
MRTCommon - A Data Dictionary Lookup Table for CONSENTGROUPS, reusable entries.



