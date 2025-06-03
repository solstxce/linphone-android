Feature:Welcome
  When app starts the first time, it must display the welcome screens

  Scenario Outline:Welcome screens displayed at first start
    Given I have a welcome Activity
    When I press skip
    Then I should be sent to the assistant Activity
