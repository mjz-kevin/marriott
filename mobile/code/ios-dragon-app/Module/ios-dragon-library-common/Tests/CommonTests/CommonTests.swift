import Testing
@testable import Common

extension Tag {
    @Tag static var currentWorkSet: Self
}


@Suite("Example Tests")
struct TestModuleTests {
    @Test func example() async throws {
        // Write your test here and use APIs like `#expect(...)` to check expected conditions.
        let module = TestModule()
        
        #expect(module.hello() == "world")
    }
}

//@Suite("")
