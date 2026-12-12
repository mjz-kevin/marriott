# Unit Testing Patterns & Examples

Examples of patterns followed when writing unit tests for the Marriott Android app.

---

## Unit Test File Name

Unit test file names should use the same name as the file being tested with "Test" appended to it:
- `{ClassName}Test.kt`
- Example: `HomeViewModel.kt` → `HomeViewModelTest.kt`
- Example: `ValidationUtils.kt` → `ValidationUtilsTest.kt`

---

## Unit Test File Location

Unit test files should mirror the package structure of the file being tested under the "test" package":
  - Example: `app/src/main/java/com/marriott/mrt/v10/core/util/ValidationUtils.kt` → `app/src/test/java/com/marriott/mrt/v10/core/util/ValidationUtilsTest.kt`

---

## Unit Test Names

- Unit test names should follow the given-when-then pattern: `given [precondition] when [action] then [result]`
- The test name should clearly describe the scenario being tested while aligning with the given-when-then pattern
- Always use backticks to wrap test function names.
- Example: `given data is loaded when viewmodel is initialised then the current state should have default values`

```kotlin
@Test
fun `given the screen loads when viewModel initialized then state has default values`() {
    setupViewModel()

    currentState.isLoading.isFalse()
    currentState.data.isNull()
}

@Test
fun `given the screen is loaded when user clicks button then navigation event emitted`() {
    setupViewModel()

    viewModel.onButtonClick()

    verifyEvent(SomeEvents.NavigateToDetailsEvent)
}

@Test
fun `given API error when loadData called then error state set`() {
    setupViewModel()

    val error = ApiError(code = 500, message = "Server Error")
    coEvery { mockRepository.fetchData() } returns Either.Failure(error)

    viewModel.loadData()

    currentState.hasError.isTrue()
    currentState.errorMessage isEqualTo error.message
}
```

---

## Test Data Setup

### DataDefaults for Complex Data Classes

Use `DataDefaults` for stubbing complex data classes:

```kotlin
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue

// Define a default value to use everywhere for a certain data type
registerDefaultValue("default string")  // All String types
registerDefaultValue(Locale.Default())  // All Locale types

// Create stubbed data
val mockModel = defaultData<GiftCardsModel>().copy(
        customerId = "test_id",
        giftCards = mockGiftCards
)
```

### Simple Data

Define reusable vals (vars only if needed) for simple test data. When possible, reuse those vals/vars when verifying:

```kotlin
private val testUserId = "test_user_123"
private val testEmail = "test@marriott.com"

private val mockGiftCard = GiftCardModelBasic(
        cardNumber = "1234567890",
        balance = 100.0,
        description = "Test Card"
)
```

---

## Mock Setups

- The codebase primarily uses **MockK** for mocking. Always import from `io.mockk`
- Do not verifying mocked return data that doesn't test functionality in the code
    - Example: If a method is mocked to return "someString", do not verify that the method returns "someString" since this is just a test of a mock

**Basic Mocking (with relaxed = true):**
```kotlin
// Use relaxed = true for most mocks
private val mockRepository: Repository = mockk(relaxed = true)
private val mockDao: Dao = mockk(relaxed = true)
private val mockBuilder: Builder = mockk(relaxed = true)
```

**Stubbing Return Values:**
```kotlin
// Regular functions
every { mockRepository.getData() } returns mockData
every { mockRepository.isEnabled() } returns true

// Suspend functions (use coEvery)
coEvery { mockRepository.fetchData() } returns Either.Success(data)
coEvery { mockRepository.saveData(any()) } just Runs

// Flows
every { mockRepository.observeData() } returns flowOf(mockData)
```

**Argument Matching:**
```kotlin
every { mockRepository.getData(any()) } returns mockData
every { mockRepository.getData(eq("test")) } returns mockData
coEvery { mockRepository.save(match { it.id == "123" }) } just Runs
```

**Verification with mocks:**
```kotlin
// Regular functions
verify { mockRepository.getData() }
verify(exactly = 2) { mockRepository.getData() }
verify(exactly = 0) { mockRepository.getData() }

// Suspend functions (use coVerify)
coVerify { mockRepository.fetchData() }
coVerify(exactly = 1) { mockRepository.saveData(any()) }

// Ordered verification
verifyOrder {
    mockRepository.fetchUser()
    mockRepository.fetchSettings()
}
```

**Argument Capture:**
```kotlin
val slot = slot<BookingModel>()
coEvery { mockDao.insert(capture(slot)) } just Runs

// Later verify captured value
slot.captured.id isEqualTo "expected"
```

---

## Testing Async Functionality (Corourtines and Flows)

**Testing Suspend Functions:**

Use `runTest` from `kotlinx.coroutines.test.runTest`:

```kotlin
import kotlinx.coroutines.test.runTest

@Test
fun `given screen is loading when data loads successfully then result is a success`() = runTest {
    // Setup
    coEvery { mockRepository.fetchData() } returns Either.Success(data)
    
    // Execute
    val result = repository.getData()
    
    // Verify using helper methods from MarriottBaseTest
    result.verifySuccess {
        this isEqualTo data
    }
}
```

**Testing Flow Emissions:**
```kotlin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList

@Test
fun `given some scenario when some event then result`() = runTest {
    every { mockRepository.observeData() } returns flowOf(data1, data2)
    
    val result = mockRepository.observeData().first()
    
    result isEqualTo data1
}

@Test
fun `given some scenario when some event then result`() = runTest {
    every { mockRepository.observeData() } returns flowOf(data1, data2, data3)
    
    val emissions = mockRepository.observeData().toList()
    
    emissions.size isEqualTo 3
    emissions[0] isEqualTo data1
    emissions[1] isEqualTo data2
}
```

---

## Helper, Extensions, and Utility Functions

### Base Class Methods

Using helper methods from base test classes when possible:
- `MarriottBaseTest`
- `MarriottBaseViewModelTest`
- `MarriottBaseComposeViewModelTest`
- `MarriottNestedViewModelTest`
- `MarriottComposeNestedViewModelTest`
- `MarriottStateGenericItemTest`
- `MarriottBaseBuilderTest`

```kotlin
// for Either<Success, Failure>
result.verifySuccess {
    // 'this' is the success value
    this isEqualTo expectedData
}

result.verifyFailure {
    // 'this' is the failure reason
    this.code isEqualTo 500
}

// For LoadingState<T>
loadingState.verifySuccess { data ->
    data.isNotNull()
}

loadingState.verifyFailure()
loadingState.verifyLoading()

// verify ViewModel event was sent
verifyEvent(SomeEvents.SomeEvent)

// verify ViewModel event was sent a certain number of times (or not at all)
verifyEvent(
	e = SomeEvents.SomeEvent,
	exactly = 0
)
verifyEvent(
	e = SomeEvents.SomeEvent,
	atLeast = 1,
	atMost = 2
)

// verify ViewModel's exposed View state
verifyState(SomeState(someValue = "expectedValue"))

```

### Other Functions

Whenever possible, use the custom assertions, extensions, and utility functions defined under `com.marriott.mrt.core_test`.

- `_Assert.kt`: Use these functions to assert values in tests whenever possible
- Examples:
```kotlin
// Boolean assertions
result.isTrue()
result.isFalse()

// Equality assertions (INFIX notation)
result isEqualTo expected
result isNotEqualTo other

// Null checks
result.isNotNull()
result.isNull()

// Numeric comparisons (INFIX notation)
count isMoreThan 0
count isAtLeast 1
count isLessThan 10
count isAtMost 5

// String assertions
text.isNotEmptyString()
text.isEmptyString()

// Instance checks
value isInstanceOf String::class.java
value isNotInstanceOf Int::class.java
```

- `TestUtils.kt`: Use these functions to support tests whenever possible
- Examples:
```kotlin
viewModel.viewState.awaitThenVerify { viewState ->
	// assert something about viewState
}
```

- `Tools.kt`: Use these functions to support tests whenever possible

---

## ViewModel Testing Patterns

Below are some examples of common ViewModel test patterns:

**1. Setup Structure:**
```kotlin
class YourViewModelTest : MarriottBaseViewModelTest<YourState, YourEvents, YourViewModel>() {
    
    // Mock all dependencies with relaxed = true
    private val mockRepository: Repository = mockk(relaxed = true)
    private val mockManager: Manager = mockk(relaxed = true)
    
    // REQUIRED: Implement viewModelProvider
    override fun viewModelProvider(): YourViewModel = YourViewModel(
        repository = mockRepository,
        manager = mockManager
    )
    
    @Test
    fun `given some scenario when some event then some result`() {
    	// Setup any data and mocks here
        setupViewModel()  // CRITICAL: always call this before invoking any functionality in the ViewModel
        // Call any ViewModel methods for the test here
        // Verify results here
    }
}
```

**2. State Verification:**
```kotlin
// Access current state
currentState.isLoading.isFalse()
currentState.data isEqualTo expectedData
currentState.errorMessage.isNull()

// Verify complete state object
verifyState(expectedState)
```

**3. Event Verification:**
```kotlin
// Verify single event
verifyEvent(SomeEvent)
verifyEvent(SomeEvent, exactly = 2)
verifyEvent(SomeEvent, exactly = 0)  // Verify event was NOT fired

// Verify multiple events in order
verifyEvents(Event1, Event2, Event3)  // Order matters!
```

---

## Optimize Code for Testing

These are situations where we should consider modifying the app code to support easier and/or more reliable unit tests.


### System.currentTimeMillis

Recommend replacing usages of `System.currentTimeMillis()` with `DeviceUtils.Application.currentSystemTimeInMillis()` because it's much simpler to mock.

Before:
```kotlin
fun someFunction() {
	// Does some logic
	val someValue = System.currentTimeMillis()
	// Does more logic
}
```

After:
```kotlin
import com.marriott.mrt.v10.core.util.DeviceUtils

fun someFunction() {
	// Does some logic
	val someValue = DeviceUtils.Application.currentSystemTimeInMillis()
	// Does more logic
}
```

---

## Common Test Failure Issues & Fixes

**Import Errors:**
- Add missing imports from `io.mockk.*`
- Add assertion imports from `com.marriott.mrt.core_test.*`
- Add `kotlinx.coroutines.test.runTest` for async tests
- Add `kotlinx.coroutines.flow.first` or `.toList()` for Flow tests

**Mock Setup Issues:**
- Check if mocks need `relaxed = true` (they usually do)
- Verify you're using `every` for regular functions, `coEvery` for suspend functions
- Make sure `just Runs` is used for Unit-returning suspend functions
- Import `io.mockk.just` and `io.mockk.Runs`

**Assertion Failures:**
- Verify expected vs actual values
- Check if you're using the correct custom assertions (`isTrue()`, `isEqualTo()`, etc.)
- Make sure infix notation is used correctly: `result isEqualTo expected` (no parentheses)

**Coroutine Issues:**
- Ensure `runTest` wraps tests with suspend functions
- Use `coEvery` and `coVerify` for suspend functions, not `every` and `verify`
- Check if Flow operations need `.first()` or `.toList()`

**ViewModel Setup:**
- Make sure `setupViewModel()` is called FIRST in every test
- Verify `viewModelProvider()` is implemented correctly
- Check that all constructor parameters are mocked

**Compilation Errors:**
- Verify package name matches source file structure
- Check that test class extends correct base class
- Ensure all types are correctly specified in generic parameters

**Test won't compile:**
- Check package name matches source file location
- Verify all imports are present
- Ensure test class extends correct base class
- Verify generic type parameters are correct

**Tests fail immediately:**
- For ViewModels: Did you call `setupViewModel()` first?
- For mocks: Do they need `relaxed = true`?
- For suspend functions: Are you using `runTest { }`?
- Are you using `coEvery`/`coVerify` for suspend functions?

**Verification fails:**
- Check if you're verifying the right mock
- For suspend functions, use `coVerify` not `verify`
- Ensure the code path actually calls the mocked method
- Check argument matching (`any()`, `eq()`, `match {}`)

**Assertion fails:**
- Verify you're using custom assertions (`isTrue()`, `isEqualTo()`)
- Check infix notation: `result isEqualTo expected` (no parentheses)
- Verify expected vs actual values are correct
- Check for timing issues with async operations
