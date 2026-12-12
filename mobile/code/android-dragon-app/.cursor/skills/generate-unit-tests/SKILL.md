---
name: generate-unit-tests
description: Generate and update unit tests for files in the Marriott Android project following our testing conventions. Use when the user asks to create unit tests, write tests, add test coverage, test a file, test a method, or update existing tests. Automatically runs tests and iterates until they pass.
---

# Generate Unit Tests Skill

Generate unit tests for files in the Marriott Android project that follow our testing patterns, base classes, and conventions. Additional examples of these can be references in the `examples.md` resource file as needed.

## When to Use This Skill

Use this skill when the user:
- Asks to "write unit tests", "generate tests", "create tests", "add tests", "update tests", or "test this file" for a file or method
- Wants to "update" or "improve" existing tests
- Requests "test coverage" for specific code
- Provides a file path with a request to test it

## Core Workflow

When generating unit tests, follow this structured approach:

### 1. Verify inputs

Ensure you have all necessary inputs without ambiguity.
- Did the user provide the name and/or path to the file that should be tested?
- Did the user specify if they want all new comprehensive tests written for this file, new tests to be added if there are any gaps, or only a specific method tested?

If there's any uncertainty around what should be tested, prompt the user to confirm before proceeding.

### 2. Analyze the Target File

1. Read the file to be tested and identify:
   - Class type (ViewModel (View or Compose UI supporting), Repository, Utility class, etc.)
   - Public methods that need testing
   - Dependencies that need mocking
   - Happy paths, edge cases, and error scenarios to cover

2. Check if any code being tested can be optimized for testing based on examples defined under "Optimize Code for Testing" in the `examples.md` file:
   - If found, prompt the user to confirm if the code should be updated before the test is created.

3. Determine the appropriate base class based on what you're testing:
   - **Use `MarriottBaseViewModelTest`** when testing:
     - Any class extending `MarriottBaseLegacyViewModel` (View UI supporting)

   - **Use `MarriottBaseComposeViewModelTest`** when testing:
     - Any class extending `MarriottBaseComposeViewModel` (Compose UI supporting)

   - **Use `MarriottNestedViewModelTest`** when testing:
     - Any class extending `MarriottNestedViewModel` (View UI supporting)

   - **Use `MarriottComposeNestedViewModelTest`** when testing:
     - Any class extending `MarriottComposeNestedViewModel` (Compose UI supporting)

   - **Use `MarriottStateGenericItemTest`** when testing:
     - Any class extending `MarriottStateGenericItem`

   - **Use `MarriottBaseBuilderTest`** when testing:
     - Any Builder class that constructs domain models
     - Examples: `GQLPropertyInfoBuilder`, `BookingModelBuilder`

   - **Use `MarriottBaseTest`** when testing:
     - Repositories
     - Utility classes/functions
     - Any other non-ViewModel, non-Builder class
     - Examples: `ValidationUtils`, `DateUtils`, `BookingRepository`

### 3. Create the Test File

1. If the unit test file doesn't already exist, create the test file following the ?Unit Test File Name" and "Unit Test File Location" patterns defined in the `examples.md` reference file.
2. Ensure the test file class extends the correct base class determined in step 2.3.

### 4. Write Comprehensive Test Cases

1. Determine which methods to create tests for:
   - If the user specified which method(s) to test, only write tests against those methods.
   - If the user specified an entire file to test, write tests for each public method.

2. For each method being tested, create tests covering:
   - **Happy Path:**
     - Valid inputs produce expected results
     - Standard use cases work correctly

   - **Edge Cases:**
     - Empty/null inputs
     - Boundary values
     - Invalid inputs

   - **Error Scenarios:**
     - API failures (if applicable)
     - Exception handling
     - Error states

3. For each test:
   - Follow the patterns and examples defined in the `examples.md` reference file.
   - Ensure each test runs independently and does not rely on or impact the state of other tests.
   - Always mock external dependencies and classes/functions outside the method being tested.

4. Clean up:
    - Ensure there are no unused imports and that imports are sorted correctly
    - Remove any unused variables or code

### 5. Run Tests and Iterate Until All Pass

After generating tests, you MUST run them and fix any failures.

The bash command to run the tests follows the format:
`./gradlew :app:testOneTstDebugUnitTest --tests "com.marriott.mrt.v10.[path to file]" --no-daemon`.

You should run this command from the root of the Marriott Android (android-dragon-app) project.

Example:
**Run the test file:**
```bash
./gradlew :app:testOneTstDebugUnitTest --tests "com.marriott.mrt.v10.core.util.ValidationUtilsTest" --no-daemon
```

**If tests fail:**
1. Read the error messages carefully
2. Identify the issue (missing import, incorrect mock setup, wrong assertion, etc.)
3. Fix the issue
4. Run tests again
5. Repeat until ALL tests pass

**DO NOT report completion until all tests pass.**
**DO NOT change the code being tested to fix the test, the test must validate the existing code.**

**Common Issues and Fixes:**
Reference the "Common Test Failure Issues & Fixes" section of the `examples.md` file to help triage issues.

**After each fix, run tests again until ALL pass.**

### 6. File Check & Report Results

Before reporting that tests are complete, verify:
- [ ] All tests compile without errors
- [ ] All tests pass (ran them as described in step 4 and verified)
- [ ] Test file has correct name (appends "Test" to source file name)
- [ ] Test file is in correct location (mirrors source structure)
- [ ] Correct base class is extended
- [ ] All dependencies are mocked (with `relaxed = true` where appropriate)
- [ ] Custom assertions are used when possible (`isTrue()`, `isEqualTo()`, etc.)
- [ ] All test names follow the given-when-then pattern, are wrapped with backticks, and describe what the method is testing
- [ ] Imports are sorted and there are no unused imports
- [ ] Test covers happy path, edge cases, and error scenarios
- [ ] Test follows patterns from `examples.md` resource file
- [ ] Any failing tests have been fixed. If running out of context and need to stop, remove the failing test and report it for manual review.

After ALL tests pass, report:
- Number of tests generated
- Test file location (with full path)
- Coverage areas (methods/scenarios tested)
- Confirmation that all tests passed
- Any edge cases or scenarios that might need manual review or additional tests
