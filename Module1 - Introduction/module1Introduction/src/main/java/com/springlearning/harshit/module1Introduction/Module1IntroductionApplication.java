package com.springlearning.harshit.module1Introduction;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

// @SpringBootApplication annotation internally has @Component annotation so DI would work in this class perfectly
@SpringBootApplication
public class Module1IntroductionApplication implements CommandLineRunner {

	final Optional<NotificationService> notificationService;

	@Autowired
	PaymentService paymentService1;  // Field Injection (Not a recommended way of DI)

	@Autowired
	PaymentService paymentService2; // Field Injection

	@Autowired(required = false) // This initialises object with null if bean not present in applicationContext. This is called an optional bean
	ExtraService extraService;

	/* 1. Constructor Injection - Preferred over field injection for DI because it helps in making the
	notificationService field 'final' which makes it immutable.
	2. Here, EmailNotificationService would have been injected if it was
	annotated with @Primary & no specific @Qualifier would have been used.
	Now, because of the @Qualifier, SmsNotificationService would be injected.
    3. @Autowired is not necessary here (but doesn't create issue if added).
    4. Also Here, Optional<NotificationService> makes it an optional bean. That means if bean isn't present in applicationContext,
    Optional.empty() would be assigned.
    5. @Nullable NotificationService would have done the same job here as Optional & that would have set the dependency as 'null' */
	public Module1IntroductionApplication(@Qualifier("smsNotification") Optional<NotificationService> notificationService) {
		this.notificationService = notificationService;
	}

	/* DI of all available beans of LoggingService type.
       1. The declared type Map<String, LoggingService> is what matters. Spring collects every LoggingService bean
	      into a map with key = bean name (e.g. consoleLoggingService) and value = the bean.
          (List<LoggingService> would give the beans without their names.)
       2. '= new HashMap<>()' is NOT required. Java first runs the field initializer (empty HashMap), then Spring
          does field injection and replaces it with its own LinkedHashMap. The initial HashMap is never used.
       3. The initializer ('= new HashMap<>()') only matters with @Autowired(required = false) when no LoggingService beans exist.
          Spring then skips injection, so the field keeps the empty HashMap instead of being null (no null check needed).
          With plain @Autowired and no beans, the app fails at startup, so the initializer never comes into play.
    */
	@Autowired
	Map<String, LoggingService> loggingServiceMap = new HashMap<>();

	public static void main(String[] args) {
		SpringApplication.run(Module1IntroductionApplication.class, args);
	}

	/* Once all beans are created by spring and DI is completed, spring runs all the CommandLineRunner
    in the application. CommandLineRunner interface provides a run method which has all the command line arguments
    passed and the method is non-static unlike main and non-static objects can be accessed here
	*/
	@Override
	public void run(String... args) throws Exception {
		paymentService1.pay();

		// Different hashCode because of prototype scope
		System.out.println(paymentService1.hashCode());
		System.out.println(paymentService2.hashCode());

		if(notificationService.isPresent()) {
			notificationService.get().notify("hello");
		}

		// var is a local variable introduced in java10. Compiler decides type at compile time
		for(var loggingService : loggingServiceMap.entrySet()) {
			System.out.println(loggingService.getKey());
			loggingService.getValue().print("log");
		}
		
		System.out.println(extraService.hashCode());
	}


	/*
      ============================================================================================
        DEPENDENCY INJECTION IN SPRING: CONSTRUCTOR vs SETTER vs FIELD INJECTION
      ============================================================================================

        RANKING: Constructor (best)  >  Setter  >  Field (worst)
        The Spring team officially recommends constructor injection for all required dependencies.

	  ------------------------------------------------------------------------------------------
        HOW SPRING CREATES A BEAN (needed to understand the differences)
      ------------------------------------------------------------------------------------------
        At startup, Spring creates every singleton bean eagerly, in this order:
         Step 1. Instantiate: call the constructor  -> CONSTRUCTOR injection happens here
         Step 2. Populate:    set @Autowired fields -> FIELD injection happens here (via reflection)
                              call @Autowired setters -> SETTER injection happens here
         Step 3. Initialise:  run @PostConstruct methods
         Step 4. Bean is ready and handed out to others.

        So with field/setter injection the object EXISTS (Step 1) before its dependencies are set
        (Step 2). With constructor injection the dependencies arrive at the same moment the object
        is born. Most of the pros and cons below come from this one fact.


        =========================================================================================
          1. CONSTRUCTOR INJECTION  (default choice for required dependencies)
        ==========================================================================================
          private final NotificationService notificationService;
          public MyService(NotificationService notificationService) {
               this.notificationService = notificationService;
          }

          HOW: Spring looks at the constructor parameters, finds a bean for each one, and calls
               new MyService(thatBean).
               One constructor takes ALL dependencies (2 dependencies = 2 params),
               not one constructor per dependency,
               because Spring calls only ONE constructor per object.

          ADVANTAGES :
           a) Fields can be 'final': assigned exactly once, never changed afterwards. The object is
              immutable, which makes it thread-safe to share
              (singleton beans are shared by all threads).
           b) Object is never half-built: it cannot exist without its dependencies, and the Java
              COMPILER enforces this (new MyService() does not compile).
              The guarantee comes from the language itself, not just from Spring.
           c) Dependencies are usable inside the constructor itself, because they are passed in as
              parameters (with field injection they would still be null at that point -> NPE).
           d) Fail-fast, never a silent null:
              constructor parameters are treated as REQUIRED.
              To create the bean, Spring must call new MyService(dep), so it has to find a bean
              for every parameter. If one is missing, Spring has nothing to pass in. Instead of
              passing null (which would only explode later as an NPE in production, on some
              user's request), Spring stops the app at startup with NoSuchBeanDefinitionException.
              The misconfiguration is caught at deploy time, with a clear message
              saying what is missing.

			 Comparison with field/setter injection:
			 - With plain @Autowired (required = true), a missing bean ALSO fails
			   at startup. Fail-fast at startup is NOT unique to constructor injection.
			 - The difference is that field/setter injection can still end up with a null
               dependency:
                 * @Autowired(required = false) -> field silently left null if bean missing
	             * object created with 'new' (in tests, or by mistake in production
	               code instead of injecting it) -> Spring never injects, fields stay null
	             * field used inside the constructor -> injection has not happened yet
             - With constructor injection none of these can happen. Spring cannot call the
               constructor without the dependencies, and the Java compiler forces anyone
               using 'new' to pass them too. So, on top of Spring, the language itself enforces this.
			   A null is only possible if you explicitly opt in (Optional<T>, @Nullable,
               ObjectProvider<T>)
           e) Dependencies are explicit: the constructor signature lists everything the class needs.
              A constructor with too many parameters (~6+) is a visible warning that the class has
              too many responsibilities and should be split (Single Responsibility Principle).
           f) Circular dependencies are detected immediately: if A needs B in its constructor
              and B needs A in its constructor, neither can be created first,
              so startup fails and forces a design fix.
           g) Not tied to Spring: it is a plain Java class, so it can be created and used without
              any container by passing the dependencies manually.

          DISADVANTAGES :
           a) More boilerplate (fields + constructor). Solved by Lombok's @RequiredArgsConstructor,
            which generates one constructor for all 'final' fields.
           b) Long parameter lists for classes with many dependencies
              (but that is a design smell anyway).
           c) Real circular dependencies cannot be resolved (usually a good thing, see f).

          ---------------------------------------------------------------------------------
            NUANCES RELATED TO CONSTRUCTOR INJECTION
		  ---------------------------------------------------------------------------------

          (i) @Autowired RULES (Spring 4.3+): it depends on the NUMBER of constructors, not on parameters.
               - Exactly one constructor        -> @Autowired optional, Spring uses it.
               - Several, one of them no-arg    -> Spring SILENTLY uses the no-arg one if @Autowired not used, dependencies never set!
               - Several, none no-arg           -> startup fails if @Autowired not used (Spring cannot choose).

             Hence, with several constructors, put @Autowired on the one Spring should use.

          (ii) OPTIONAL DEPENDENCIES with constructor injection (opt out of the "required" default):
               Optional<T> param      -> receives Optional.empty() if bean is missing (used in this class)
               @Nullable T param      -> receives null if bean is missing
               ObjectProvider<T> param -> lazy handle; call getIfAvailable() whenever you need it


		============================================================================================
          2. SETTER INJECTION  (for optional or changeable dependencies)
        ============================================================================================
           private ExtraService extraService;
           @Autowired(required = false)
           public void setExtraService(ExtraService extraService) {
               this.extraService = extraService;
           }

           HOW: Spring first creates the object (any constructor), then calls the @Autowired setter
                method, passing in the bean.

           ADVANTAGES :
             a) Natural fit for OPTIONAL dependencies: with required = false the setter is simply not
                called if the bean is missing, and the field keeps its default/fallback value.
             b) The dependency can be replaced after creation (re-configuration at runtime), and the
                setter can contain logic (validation, logging, deriving other values).
             c) Can break circular dependencies (A gets B after both exist).
                Note: Spring Boot 2.6+ forbids circular references by default
                (spring.main.allow-circular-references=false).
             d) Dependencies can be supplied manually outside Spring (e.g. in unit tests)
                so it is better than field injection in that respect.
                With field injection that would need reflection or Mockito's @InjectMocks.

           DISADVANTAGES :
             a) Field cannot be 'final': the object is mutable, anyone can call the setter again.
             b) Object exists in a half-built state between construction and the setter call.
             c) Nothing forces callers to call the setter: when the object is created
                outside Spring (unit tests, or 'new' by mistake in production code),
                new MyService() compiles and the dependency stays null -> NPE later.
             d) Dependencies are spread across methods, less obvious than one constructor.


       ============================================================================================
          3. FIELD INJECTION  (worst: avoid in production code)
       ============================================================================================
           @Autowired
           PaymentService paymentService;

           HOW: Spring creates the object, then uses REFLECTION to write the bean directly into the
                field, bypassing any constructor or setter (it works even on private fields).

           ADVANTAGES :
             a) Shortest, most readable syntax: one annotation, no constructor or setter.
             (That is the only real advantage.)

           DISADVANTAGES :
             a) Field cannot be 'final' (it is assigned after construction), so no immutability.
             b) Only Spring can set the field. Created any other way (new MyService()), it compiles fine
                and the field is silently null -> NPE only when the method runs. The guarantee comes
                from Spring alone, not from the Java language.
             c) Field is still null inside the constructor (injection happens in Step 2, after the
                constructor in Step 1). Using it there throws an NPE.
             d) Hidden dependencies: you must scan every field to know what the class needs, and it is
                easy to keep adding @Autowired fields until the class silently becomes too large.
             e) Tightly coupled to the DI container: the class does not work as a normal Java object.
             f) Hides circular dependencies instead of surfacing them early.
             g) IntelliJ warns about it: "Field injection is not recommended".
                NOTE: with the default @Autowired (required = true), a missing bean STILL fails at startup,
                same as constructor injection. The NPE risk appears when Spring does not do the injection
                (object created with new, field used in constructor, or required = false).


       ==========================================================================================
          WHEN TO USE WHAT
       ==========================================================================================

           | Situation                                     | Use                                       |
           |-----------------------------------------------|-------------------------------------------|
           | Required dependency (the vast majority)       | Constructor injection                     |
           | Optional dependency                           | Constructor + Optional/@Nullable/         |
           |                                               | ObjectProvider, or setter (required=false)|
           | Dependency must change after creation         | Setter injection                          |
           | Breaking a circular dependency (last resort)  | Setter (better: redesign the classes)     |
           | Spring test classes (@SpringBootTest)         | Field injection is acceptable (Spring     |
           |                                               | creates the test class, never 'new')      |
           | Production code                               | Never field injection                     |

           RULE OF THUMB: one constructor, all required dependencies as 'final' fields, generated by
           Lombok's @RequiredArgsConstructor. Use a setter only for a genuinely optional or
           changeable dependency.
	 */
}
