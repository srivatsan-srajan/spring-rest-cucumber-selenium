PREVAJ QA AUTOMATION FRAMEWORK

1.  PROJECT OVERVIEW
-   This is a Maven-based API and UI automation framework built with Java,
    Spring Boot, Cucumber, REST Assured and Selenium WebDriver.
-   The API scenarios cover user retrieval, pagination, user creation,
    delayed responses, and successful and unsuccessful login.
-   The UI scenarios cover login, product selection, cart validation, item
    removal, and checkout price, tax and total validation.
-   The framework includes unit tests, API contract tests and end-to-end
    Cucumber scenarios. It supports different browsers, headless execution,
    parallel test execution and CI/CD execution through GitHub Actions.

2.  TECHNOLOGY STACK
-   Java 25 language and compiler target
-   Maven 3.9.16 (through Maven Wrapper)
-   Spring Boot 4.2.0
-   Spring Framework 7.1.0
-   Cucumber 7.33.0
-   JUnit Jupiter 6.1.3 / JUnit Platform 6.1.3
-   REST Assured 5.5.6
-   Selenium WebDriver 4.51.0
-   Jackson Databind 2.21.8
-   Mockito 5.24.0
-   GitHub Actions

Spring Boot manages the versions of several dependencies, including
Spring Framework, Selenium and Jackson. Refer to the root pom.xml and
module POM files for the declared versions and dependency management.

3.  FRAMEWORK CAPABILITIES

-   Module separation: The Maven reactor separates generic automation
    contracts, API automation and UI automation into independent
    modules.
-   API extension: New API clients and modules can be added using the
    existing structure. Common request settings are kept separate from
    API operations.
-   Authentication: API authentication is handled separately through an
    authentication strategy. This makes it easier to support other
    authentication methods.
-   Browser support: Chrome, Firefox and Edge are supported through
    separate browser factories. Browser selection and settings are
    configurable.
-   Reusable UI components: BasePage provides common wait and
    interaction methods. Page Objects contain page-specific locators and
    actions.
-   Dependency injection: Spring creates and injects framework
    components and their dependencies.
-   Scenario isolation: Scenario-scoped objects keep browser instances
    and scenario data separate, supporting parallel execution.
-   Diagnostics: automation-core defines framework-independent
    diagnostic contracts. The API module publishes structured request
    events, while the UI module captures failure screenshots, the
    current URL and available browser console logs.
-   Unit testing: Individual API and UI logic can be tested without
    running complete workflows.
-   API contract testing: Request and response data is checked against
    JSON schemas.
-   Parallel and headless execution: Cucumber supports parallel scenario
    execution. UI scenarios receive separate browser instances. Headless
    mode supports CI execution.
-   Configuration: API and UI settings are maintained independently in
    their respective modules. The API key is supplied separately through
    an environment variable or system property.
-   CI/CD integration: API and UI tests run as separate GitHub Actions
    jobs.

The framework provides a modular base for adding API integrations, UI
pages and test coverage without putting all responsibilities into the
same classes.

4.  PROJECT STRUCTURE AND RESPONSIBILITIES

The repository is a Maven multi-module project.

Root project (pom.xml)
-   Parent Maven project.
-   Defines the reactor modules and shared dependency/plugin management.

automation-core
Contains framework-independent contracts shared by the API and UI
modules.
-   auth/AuthenticationStrategy defines the generic authentication
    contract.
-   driver/DriverFactory defines the generic driver-factory contract.
-   diagnostics/ contains:
    -   DiagnosticEvent
    -   DiagnosticSeverity
    -   DiagnosticCollector
    -   DiagnosticArtifactCollector
-   This module does not depend on Selenium, Cucumber, REST Assured or
    Spring.

api-automation
Contains API automation implementation, tests and API-specific
resources.
-   src/test/java contains API authentication, API clients,
    configuration, scenario context, contract validation, ReqRes
    operations, payloads, step definitions and unit/contract tests.
-   ApiDiagnosticCollector implements the shared diagnostic event
    contract using the module’s logging implementation.
-   src/test/resources contains the API feature file, JSON schemas,
    response fixtures and module-specific configuration.

ui-automation
Contains UI automation implementation, tests and UI-specific resources.
-   src/test/java contains UI business logic, configuration, scenario
    context, diagnostics, browser factories, hooks, Page Objects, step
    definitions and unit tests.
-   UiDiagnostics implements the shared artifact-capture contract and
    attaches failure evidence to the Cucumber scenario.
-   src/test/resources contains the UI feature file and module-specific
    configuration.

Test resources

API resources are maintained under:
api-automation/src/test/resources/
-   features/Api-Test.feature defines the API scenarios.
-   contract/schema/ contains JSON schemas used to validate API request
    and response structures.
-   contract/response/ contains sample valid and invalid JSON response
    fixtures.
-   config/application.properties contains API settings.
-   junit-platform.properties contains the API module’s JUnit Platform
    execution settings, where configured.
-   logback-test.xml contains logging configuration for API test
    execution.

UI resources are maintained under:
ui-automation/src/test/resources/
-   features/Ui-Test.feature defines the UI scenarios.
-   config/application.properties contains UI settings.
-   junit-platform.properties contains the UI module’s JUnit Platform
    execution settings.
-   logback-test.xml contains logging configuration for UI test
    execution.

5.  DESIGN DECISIONS
-   Spring application setup: Spring Boot starts the test application
    context. CucumberSpringConfiguration connects the Cucumber test run
    to this context.
-   Dependency injection: Framework components receive their
    dependencies through constructor injection. This makes dependencies
    clear and makes the classes easier to test.
-   Scenario lifecycle: WebDriver, Page Objects and scenario context
    objects use scenario scope. Each scenario gets its own browser and
    scenario data.
-   Browser selection: DriverFactoryRegistry selects a browser factory
    by name. Each browser has its own factory, so browser-specific
    options stay in the relevant factory.
-   API authentication: AuthenticationStrategy separates API key
    handling from API request operations. ApiKeyAuthentication supplies
    the configured key through the required request header.
-   API client and module separation: BaseApiClient holds common request
    settings. ReqResApiClient handles HTTP requests. ReqResModule groups
    the API operations and their validation.
-   API contract validation: ApiContractValidator checks request and
    response data against JSON schemas. It is used by ReqResModule for
    live API validation and by the contract tests for fixture
    validation.
-   Pagination: UserPaginationService retrieves each page, checks the
    pagination metadata and combines the user records.
    PaginationCalculator contains the page calculations.
-   Response mapping: API request and response data is represented using
    Java classes. UserListResponse ignores unknown JSON fields so that
    additional fields do not automatically break response mapping.
-   Page Object Model: Page Objects contain page-specific locators and
    actions. BasePage provides common wait and interaction methods.
-   UI calculations: Product names and independently defined expected
    unit prices are provided through the feature file. Expected prices
    are maintained in the scenario context and updated when products are removed.
    PricingCalculator uses BigDecimal to independently calculate the expected subtotal, tax and total.
    Checkout-displayed product prices and totals are validated against these expected values.
-   Configuration: API and UI settings are held in their respective
    module application.properties files and can be overridden through
    system properties. The API key is supplied through an environment
    variable or system property.
-   UI-only hooks: Browser setup and cleanup are applied only to
    scenarios tagged with @ui. API scenarios do not start a browser.
-   Parallel execution: Cucumber and JUnit Platform settings control
    parallel execution. Each UI scenario receives its own
    scenario-scoped WebDriver and Page Objects.
-   Layered test coverage: Unit tests check individual Java logic,
    contract tests check API request and response structures, and
    Cucumber scenarios exercise complete API and UI workflows.
-   Shared contracts: automation-core contains generic contracts used by
    the API and UI modules. Module-specific implementations remain
    within their respective modules.

6.  UNIT AND CONTRACT TEST COVERAGE
The framework includes three levels of test coverage.

UNIT TESTS
Unit tests check individual pieces of business logic without running
complete API or UI workflows.

API unit tests:
-   PaginationCalculatorTest
UI unit tests:
-   CartManagerTest
-   PricingCalculatorTest

API CONTRACT TESTS
Contract tests check valid and invalid API request and response data
against expected JSON structures.

Current test classes:
-   ReqResModuleContractTest
-   CreateUserContractTest
-   GetUsersContractTest
-   GetUserByIdContractTest
-   LoginContractTest

JSON schemas are stored under:
-   api-automation/src/test/resources/contract/schema/

They define the expected structure and data types for API requests and
responses. The create-user request is checked against its request schema
before the API call is made.

Sample response JSON files are stored under:
-   api-automation/src/test/resources/contract/response/

These fixtures provide valid and invalid examples for contract tests.
The tests check that valid responses pass schema validation and that
responses with missing or incorrectly typed fields are rejected.

ReqResModule also validates actual API responses against the relevant
schemas when it calls the live API.

CUCUMBER SCENARIOS

Cucumber scenarios cover the API and UI workflows defined in the
module-specific feature files:

-   api-automation/src/test/resources/features/Api-Test.feature
-   ui-automation/src/test/resources/features/Ui-Test.feature

They exercise the framework components together and check complete
workflows.

Each level has a different purpose: unit tests validate individual
logic, contract tests validate API request and response structures, and
Cucumber scenarios validate complete workflows.

7.  CONFIGURATION

Default framework settings are maintained separately in each module.
-   API: api-automation/src/test/resources/config/application.properties
-   UI: ui-automation/src/test/resources/config/application.properties

The API properties file contains the API base URL, API key placeholder
and API key header.

The UI properties file contains the UI base URL, default browser and
headless execution setting.

The API key is read from the REQRES_API_KEY environment variable through
the property placeholder. It can also be overridden through the
framework.api.api-key system property.

Other UI settings can be overridden through system properties. For
example:

-   Browser: -Dframework.ui.browser=firefox
-   Headless mode: -Dframework.ui.headless=true
-   Wait timeout: -Dframework.ui.timeout-seconds=15

System properties take precedence over values in application.properties.

Cucumber/JUnit Platform execution settings are maintained in the
relevant module’s junit-platform.properties file, where present.

Parallel execution can be enabled through Maven system properties.

8.  TEST EXECUTION

The project includes Maven Wrapper files, so a separate Maven
installation is not required. The wrapper downloads and uses the Maven
version configured in the project.

Basic commands

macOS / Linux:

Full reactor build and test: ./mvnw clean verify

Run API tests: ./mvnw -pl api-automation -am clean test

Run UI tests: ./mvnw -pl ui-automation -am clean test

Windows:

Full reactor build and test: mvnw.cmd clean verify

Run API tests: mvnw.cmd -pl api-automation -am clean test

Run UI tests: mvnw.cmd -pl ui-automation -am clean test

The -pl option selects a module and -am also builds its required reactor
dependencies. The API and UI modules can be tested independently while
reusing automation-core.

Common execution options

Run the full regression suite: ./mvnw clean verify

Run API tests only: ./mvnw -pl api-automation -am clean test

Run UI tests only: ./mvnw -pl ui-automation -am clean test

Run UI tests with Firefox: ./mvnw -pl ui-automation -am clean test
-Dframework.ui.browser=firefox

Run UI tests with Edge: ./mvnw -pl ui-automation -am clean test
-Dframework.ui.browser=edge

Run UI tests in headless mode: ./mvnw -pl ui-automation -am clean test
-Dframework.ui.headless=true

Run the full suite with parallel Cucumber execution: ./mvnw clean verify
-Dcucumber.execution.parallel.enabled=true
-Dcucumber.execution.parallel.config.fixed.parallelism=4
-Dcucumber.execution.parallel.config.fixed.max-pool-size=4

Run UI tests in parallel and headless mode: ./mvnw -pl ui-automation -am clean test
-Dframework.ui.headless=true
-Dcucumber.execution.parallel.enabled=true
-Dcucumber.execution.parallel.config.fixed.parallelism=4
-Dcucumber.execution.parallel.config.fixed.max-pool-size=4

API key configuration

The API key is required for API execution. Supply it through an
environment variable.

macOS / Linux (Bash or Zsh):
export REQRES_API_KEY=YOUR_API_KEY
./mvnw -pl api-automation -am clean test

Windows Command Prompt (CMD):
set “REQRES_API_KEY=YOUR_API_KEY”
mvnw.cmd -pl api-automation -am clean test

Windows PowerShell:
$env:REQRES_API_KEY = “YOUR_API_KEY”
.\mvnw.cmd -pl api-automation -am clean test

The API key can also be supplied through a Maven system property:
./mvnw -pl api-automation -am clean test -Dframework.api.api-key=YOUR_API_KEY

Replace YOUR_API_KEY with the actual key.

9.  CI/CD PIPELINE

GitHub Actions automates API and UI test execution through:

.github/workflows/prevaj-qa-automation.yml

The workflow is triggered by:

-   Pushes to the main branch.
-   Pull requests against main.
-   Manual execution through workflow_dispatch, if enabled in the
    workflow.

The pipeline contains two independent jobs that can run concurrently.

API AUTOMATION JOB
1.  Checks out the source code.
2.  Sets up Java 25 using Temurin and enables Maven dependency caching.
3.  Reads the API key from the GitHub repository secret REQRES_API_KEY.
4.  Executes API tests using the api-automation module and its required
    reactor dependencies.
5.  Uploads API Surefire and Cucumber HTML report artifacts.

UI AUTOMATION JOB
1.  Checks out the source code.
2.  Sets up Java 25 using Temurin and enables Maven dependency caching.
3.  Executes UI tests using the ui-automation module and its required
    reactor dependencies.
4.  Runs Chrome in headless mode.
5.  Uploads UI Surefire and Cucumber HTML report artifacts.

The workflow uploads four report artifacts:
-   api-surefire-reports
-   api-cucumber-report
-   ui-surefire-reports
-   ui-cucumber-report

The artifacts are configured for 14-day retention.

The API key is configured under GitHub repository Settings > Secrets and
variables > Actions.

10. REPORTING AND DIAGNOSTICS

The Cucumber HTML reports are generated separately by each module:
-   API: api-automation/reports/cucumber-report/cucumber.html
-   UI: ui-automation/reports/cucumber-report/ui-cucumber.html

They provide feature-level, scenario-level and step-level execution
results, including execution durations.

When a UI scenario fails, the framework attempts to attach:
-   A screenshot.
-   The current browser URL.
-   Browser console logs, where supported by the browser.

Chrome browser logging is configured through Chrome options.

API request diagnostics are published as structured events and logged
with request method, URI, status and duration information.

Maven Surefire reports are generated separately under each module:
-   api-automation/target/surefire-reports/
-   ui-automation/target/surefire-reports/

These include XML and text results. XML reports are useful for CI
systems, while text reports provide a quick view of test results and
failures.

11. FEATURE FILE ISSUES AND ENHANCEMENTS

API-Test.feature
- Corrected successful-login scenario wording from unsuccessful to successful.
- Quoted Name and Job parameters in the CREATE USER scenario to support multiword values.
- Replaced the missing-password scenario with a plain-text expected error message to avoid possible malformed JSON error fragment.
- Added assertions for successful login response status and authentication token.
- Strengthened user-list validation with total user count and unique user ID checks.
- Added expected response data validation for single-user and create-user scenarios.

UI-Test.feature
- Added a product price table containing independent expected unit prices.
- Updated the add-items step to read product names and expected prices.
- Added individual product-price validation against checkout-displayed prices.
- Calculated expected subtotal independently of the checkout page and validated displayed subtotal, tax and total.
- Retained validation of product quantities and exact products remaining in the cart after removal.

12. ISSUES AND RESOLUTIONS
-   API key configuration: API execution initially failed when the
    REQRES_API_KEY environment variable was missing or empty. A
    validation check was added to ApiKeyAuthentication so the framework
    reports a clear error instead of sending requests without an API
    key.
-   API contract test setup: Contract test setup was simplified by using
    a shared helper to load JSON fixtures and access the schema
    validator. Schema validation was centralised in ApiContractValidator
    to avoid repeating the same validation logic. ObjectMapper was also
    configured as a Spring bean for dependency injection.
-   API request validation: The create-user request is validated against
    create-user-request-schema.json before the HTTP request is sent.
    Invalid request data is rejected before the API client is called.
-   API response validation: Actual API responses are checked against
    the relevant JSON schemas. Contract tests also use sample valid and
    invalid JSON fixtures to check that schema validation accepts valid
    data and rejects missing or incorrectly typed fields.
-   API pagination: UserPaginationService retrieves all pages and checks
    the pagination metadata, calculated page count and final number of
    records. The Cucumber scenario also checks that user IDs are
    positive and unique and that required user fields are present.
-   Dynamic UI elements: Some UI elements took time to appear or update,
    especially during cart updates and page navigation. Explicit waits
    were added instead of fixed delays.
-   Checkout validation locator: The checkout error-message locator did
    not initially match the application’s HTML. It was corrected to use
    the appropriate data-test selector.
-   Checkout mandatory-field validation: Separate scenarios initially
    checked missing first name, last name and postal code. These checks
    were combined into one scenario that submits the form more than once
    and checks each required field. The application retains values
    entered before a validation failure.
-   Scoped browser setup and teardown: Browser setup and cleanup are
    restricted to scenarios tagged with @ui. This prevents API scenarios
    from starting unnecessary browser instances. The browser is closed
    after each UI scenario.
-   Chrome browser options: Chrome displayed a generic password dialog
    after login. Chrome options were added to disable the browser
    password manager features that caused the dialog.
-   Spring dependency injection: Spring Boot was introduced to manage
    the test application context and inject framework dependencies.
    Configuration properties are bound to dedicated API and UI property
    classes. Scenario-scoped objects keep browser and test data
    separate.
-   Parallel execution and scenario isolation: Parallel UI execution
    requires each scenario to have its own browser and test data.
    Scenario-scoped WebDriver, Page Objects and context objects are used
    to prevent scenarios from sharing state.
-   Maven module separation: The Maven reactor consists of automation-core,
    api-automation and ui-automation modules. API and UI tests are selected
    directly using Maven module selection, with required upstream
    modules included in the reactor build.
-   Cucumber report upload: API and UI Cucumber reports are generated in
    their respective module report directories. The GitHub Actions
    workflow uploads each report separately.

13. LATEST REGRESSION RESULTS

The latest full regression run included 55 tests:
-   8 API unit tests.
-   19 UI unit tests.
-   14 API contract tests.
-   14 Cucumber scenarios.

The run completed with zero failures and zero errors.

Additional local runs were also completed with different browser and
execution settings, including Chrome, Firefox and Edge, headed and
headless execution, and parallel UI execution.