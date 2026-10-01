# Objective

Develop a round trip BMML test class in bmm-tools :bmmPublish.

# Detailed Requirement

## Test class

Build out the BmmRoundTripTest class in the :bmmPublish module.

In the setup phase, it should parse all BMML files, in a similar fashion to the publisher. Report but otherwise ignore files that fail to parse.

In the test phase, it should generate just the BMML syntax output (as the publisher does), i.e. don't publish anything else. This can be done in memory. 

Compare each generated output with the original, using the following rules:

* ignore the banner comment at the top of each file in the comparison - these are not output in the generated files.
* ignore white space differences.

Report each failure in the console output.

At the end, report the number of passes and fails.

## Test data

The test class will use a copy of the openEHR bmml files that I have added to the test/resources area.

# Testing

Create a test using some created BMM classes that can be defined in bmml files, as can be found in bmmParser/src/test/resources/bmml/pass. Create some new classes using a top class 'Person' and some typical related classes like 'PersonName' and so on. Create test BMML files of sufficient complexity that the visitor can be exercised properly.

