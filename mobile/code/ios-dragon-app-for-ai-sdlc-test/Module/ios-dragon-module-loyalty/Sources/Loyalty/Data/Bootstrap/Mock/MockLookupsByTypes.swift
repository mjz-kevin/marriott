//
//  MockLookupsByType.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/17/25.
//
import UXL

struct MockLookupsByTypes: UXLMockable, @unchecked Sendable {
    
    
    typealias Query = UXLGraph.IOSChinaLookupsByTypeQuery
    
    
    nonisolated(unsafe) static var mockResultString: String = """
    {
      "data": {
        "lookupsByTypes": [
          {
            "__typename": "Lookups",
            "label": "Activities_options_list_gpc8",
            "lookups": [
              {
                "__typename": "Lookup",
                "code": "BCH",
                "description": null,
                "enumCode": "BCH",
                "label": "Beach/Water Sports"
              },
              {
                "__typename": "Lookup",
                "code": "COOK",
                "description": null,
                "enumCode": "COOK",
                "label": "Cooking"
              },
              {
                "__typename": "Lookup",
                "code": "KIDACT",
                "description": null,
                "enumCode": "KIDACT",
                "label": "Kids Activities"
              },
              {
                "__typename": "Lookup",
                "code": "MUSIC",
                "description": null,
                "enumCode": "MUSIC",
                "label": "Live Music/Concerts"
              },
              {
                "__typename": "Lookup",
                "code": "CULTR",
                "description": null,
                "enumCode": "CULTR",
                "label": "Local Culture/Excursions"
              },
              {
                "__typename": "Lookup",
                "code": "WNTRACT",
                "description": null,
                "enumCode": "WNTRACT",
                "label": "Mountain/Winter Sports"
              },
              {
                "__typename": "Lookup",
                "code": "NATR",
                "description": null,
                "enumCode": "NATR",
                "label": "Nature & Wildlife"
              },
              {
                "__typename": "Lookup",
                "code": "SHOP",
                "description": null,
                "enumCode": "SHOP",
                "label": "Shopping"
              },
              {
                "__typename": "Lookup",
                "code": "SPORT",
                "description": null,
                "enumCode": "SPORT",
                "label": "Sports Viewing"
              },
              {
                "__typename": "Lookup",
                "code": "THTR",
                "description": null,
                "enumCode": "THTR",
                "label": "Theatre & Fine Arts"
              },
              {
                "__typename": "Lookup",
                "code": "WINEBEER",
                "description": null,
                "enumCode": "WINEBEER",
                "label": "Wine/Beer Enthusiast"
              }
            ]
          },
          {
            "__typename": "Lookups",
            "label": "Fitness_options_list_gpc8",
            "lookups": [
              {
                "__typename": "Lookup",
                "code": "AROBCS",
                "description": null,
                "enumCode": "AROBCS",
                "label": "Cardio"
              },
              {
                "__typename": "Lookup",
                "code": "CYCL",
                "description": null,
                "enumCode": "CYCL",
                "label": "Cycling"
              },
              {
                "__typename": "Lookup",
                "code": "HIKWLK",
                "description": null,
                "enumCode": "HIKWLK",
                "label": "Hiking/Walking"
              },
              {
                "__typename": "Lookup",
                "code": "RUN",
                "description": null,
                "enumCode": "RUN",
                "label": "Running"
              },
              {
                "__typename": "Lookup",
                "code": "WGTLFT",
                "description": null,
                "enumCode": "WGTLFT",
                "label": "Strength Training"
              },
              {
                "__typename": "Lookup",
                "code": "SWIM",
                "description": null,
                "enumCode": "SWIM",
                "label": "Swimming"
              },
              {
                "__typename": "Lookup",
                "code": "TENS",
                "description": null,
                "enumCode": "TENS",
                "label": "Tennis"
              },
              {
                "__typename": "Lookup",
                "code": "YOGPIL",
                "description": null,
                "enumCode": "YOGPIL",
                "label": "Yoga/Pilates"
              }
            ]
          },
          {
            "__typename": "Lookups",
            "label": "Food_preferences_options_list_gpc8",
            "lookups": [
              {
                "__typename": "Lookup",
                "code": "APPTZR",
                "description": null,
                "enumCode": "APPTZR",
                "label": "Appetizers"
              },
              {
                "__typename": "Lookup",
                "code": "BRKFAST",
                "description": null,
                "enumCode": "BRKFAST",
                "label": "Breakfast Foods"
              },
              {
                "__typename": "Lookup",
                "code": "CANDY",
                "description": null,
                "enumCode": "CANDY",
                "label": "Candy"
              },
              {
                "__typename": "Lookup",
                "code": "CHCLTE",
                "description": null,
                "enumCode": "CHCLTE",
                "label": "Chocolate"
              },
              {
                "__typename": "Lookup",
                "code": "FRUIT",
                "description": null,
                "enumCode": "FRUIT",
                "label": "Fruit"
              },
              {
                "__typename": "Lookup",
                "code": "SNKBAR",
                "description": null,
                "enumCode": "SNKBAR",
                "label": "Granola/Health Bars"
              },
              {
                "__typename": "Lookup",
                "code": "NODLDISH",
                "description": null,
                "enumCode": "NODLDISH",
                "label": "Noodle Dishes"
              },
              {
                "__typename": "Lookup",
                "code": "PASTA",
                "description": null,
                "enumCode": "PASTA",
                "label": "Pasta"
              },
              {
                "__typename": "Lookup",
                "code": "PIZZA",
                "description": null,
                "enumCode": "PIZZA",
                "label": "Pizza"
              },
              {
                "__typename": "Lookup",
                "code": "RICEDISH",
                "description": null,
                "enumCode": "RICEDISH",
                "label": "Rice Dishes"
              },
              {
                "__typename": "Lookup",
                "code": "SNDWCH",
                "description": null,
                "enumCode": "SNDWCH",
                "label": "Sandwiches"
              },
              {
                "__typename": "Lookup",
                "code": "FRZNTRET",
                "description": null,
                "enumCode": "FRZNTRET",
                "label": "Snacks - Frozen"
              },
              {
                "__typename": "Lookup",
                "code": "SLTYSNAK",
                "description": null,
                "enumCode": "SLTYSNAK",
                "label": "Snacks - Salty"
              },
              {
                "__typename": "Lookup",
                "code": "SWTSNAK",
                "description": null,
                "enumCode": "SWTSNAK",
                "label": "Snacks - Sweet"
              },
              {
                "__typename": "Lookup",
                "code": "YOGRT",
                "description": null,
                "enumCode": "YOGRT",
                "label": "Yogurt"
              }
            ]
          },
          {
            "__typename": "Lookups",
            "label": "Dietary_alert_list_gpc8",
            "lookups": [
              {
                "__typename": "Lookup",
                "code": "AGLUFRE",
                "description": null,
                "enumCode": "AGLUFRE",
                "label": "Gluten Free"
              },
              {
                "__typename": "Lookup",
                "code": "KOSHAL",
                "description": null,
                "enumCode": "KOSHAL",
                "label": "Kosher/Halal"
              },
              {
                "__typename": "Lookup",
                "code": "LOWFAT",
                "description": null,
                "enumCode": "LOWFAT",
                "label": "Low Fat"
              },
              {
                "__typename": "Lookup",
                "code": "LOWSODM",
                "description": null,
                "enumCode": "LOWSODM",
                "label": "Low Sodium"
              },
              {
                "__typename": "Lookup",
                "code": "LOWSUGR",
                "description": null,
                "enumCode": "LOWSUGR",
                "label": "Low Sugar"
              },
              {
                "__typename": "Lookup",
                "code": "NOALCH",
                "description": null,
                "enumCode": "NOALCH",
                "label": "No Alcohol"
              },
              {
                "__typename": "Lookup",
                "code": "NOBEEF",
                "description": null,
                "enumCode": "NOBEEF",
                "label": "No Beef"
              },
              {
                "__typename": "Lookup",
                "code": "NODAIRY",
                "description": null,
                "enumCode": "NODAIRY",
                "label": "No Dairy"
              },
              {
                "__typename": "Lookup",
                "code": "NOEGGS",
                "description": null,
                "enumCode": "NOEGGS",
                "label": "No Eggs"
              },
              {
                "__typename": "Lookup",
                "code": "NOFISH",
                "description": null,
                "enumCode": "NOFISH",
                "label": "No Fish"
              },
              {
                "__typename": "Lookup",
                "code": "NONUT",
                "description": null,
                "enumCode": "NONUT",
                "label": "No Nuts"
              },
              {
                "__typename": "Lookup",
                "code": "NOPEANUT",
                "description": null,
                "enumCode": "NOPEANUT",
                "label": "No Peanuts"
              },
              {
                "__typename": "Lookup",
                "code": "NOPORK",
                "description": null,
                "enumCode": "NOPORK",
                "label": "No Pork"
              },
              {
                "__typename": "Lookup",
                "code": "NOSHLFSH",
                "description": null,
                "enumCode": "NOSHLFSH",
                "label": "No Shellfish"
              },
              {
                "__typename": "Lookup",
                "code": "NOSOY",
                "description": null,
                "enumCode": "NOSOY",
                "label": "No Soy"
              },
              {
                "__typename": "Lookup",
                "code": "NOWHEAT",
                "description": null,
                "enumCode": "NOWHEAT",
                "label": "No Wheat"
              },
              {
                "__typename": "Lookup",
                "code": "AVEGAN",
                "description": null,
                "enumCode": "AVEGAN",
                "label": "Vegan"
              },
              {
                "__typename": "Lookup",
                "code": "AVEGTRN",
                "description": null,
                "enumCode": "AVEGTRN",
                "label": "Vegetarian"
              }
            ]
          },
          {
            "__typename": "Lookups",
            "label": "Bevarage_alcohol_options_list_gpc8",
            "lookups": [
              {
                "__typename": "Lookup",
                "code": "BEER",
                "description": null,
                "enumCode": "BEER",
                "label": "Beer"
              },
              {
                "__typename": "Lookup",
                "code": "BORBN",
                "description": null,
                "enumCode": "BORBN",
                "label": "Bourbon"
              },
              {
                "__typename": "Lookup",
                "code": "COGNBRDY",
                "description": null,
                "enumCode": "COGNBRDY",
                "label": "Cognac/Brandy"
              },
              {
                "__typename": "Lookup",
                "code": "GIN",
                "description": null,
                "enumCode": "GIN",
                "label": "Gin"
              },
              {
                "__typename": "Lookup",
                "code": "NONALBEER",
                "description": null,
                "enumCode": "NONALBEER",
                "label": "Non-Alcoholic - Beer"
              },
              {
                "__typename": "Lookup",
                "code": "NONALMCKTL",
                "description": null,
                "enumCode": "NONALMCKTL",
                "label": "Non-Alcoholic - Mocktail"
              },
              {
                "__typename": "Lookup",
                "code": "RUM",
                "description": null,
                "enumCode": "RUM",
                "label": "Rum"
              },
              {
                "__typename": "Lookup",
                "code": "SCOTCH",
                "description": null,
                "enumCode": "SCOTCH",
                "label": "Scotch Whiskey"
              },
              {
                "__typename": "Lookup",
                "code": "TEQLA",
                "description": null,
                "enumCode": "TEQLA",
                "label": "Tequila"
              },
              {
                "__typename": "Lookup",
                "code": "VODKA",
                "description": null,
                "enumCode": "VODKA",
                "label": "Vodka"
              },
              {
                "__typename": "Lookup",
                "code": "WHSKY",
                "description": null,
                "enumCode": "WHSKY",
                "label": "Whiskey"
              },
              {
                "__typename": "Lookup",
                "code": "REDWNE",
                "description": null,
                "enumCode": "REDWNE",
                "label": "Wine - Red"
              },
              {
                "__typename": "Lookup",
                "code": "ROSEWNE",
                "description": null,
                "enumCode": "ROSEWNE",
                "label": "Wine - Rose"
              },
              {
                "__typename": "Lookup",
                "code": "CHMPSPRK",
                "description": null,
                "enumCode": "CHMPSPRK",
                "label": "Wine - Sparkling"
              },
              {
                "__typename": "Lookup",
                "code": "WHTWNE",
                "description": null,
                "enumCode": "WHTWNE",
                "label": "Wine - White"
              }
            ]
          },
          {
            "__typename": "Lookups",
            "label": "Beverage_non_alcohol_list_gpc8",
            "lookups": [
              {
                "__typename": "Lookup",
                "code": "COFDECAF",
                "description": null,
                "enumCode": "COFDECAF",
                "label": "Coffee - Decaf"
              },
              {
                "__typename": "Lookup",
                "code": "COFFEE",
                "description": null,
                "enumCode": "COFFEE",
                "label": "Coffee - Regular"
              },
              {
                "__typename": "Lookup",
                "code": "COFSPCLTY",
                "description": null,
                "enumCode": "COFSPCLTY",
                "label": "Coffee - Specialty"
              },
              {
                "__typename": "Lookup",
                "code": "ENRGYDRK",
                "description": null,
                "enumCode": "ENRGYDRK",
                "label": "Energy Drink"
              },
              {
                "__typename": "Lookup",
                "code": "JUICE",
                "description": null,
                "enumCode": "JUICE",
                "label": "Juice"
              },
              {
                "__typename": "Lookup",
                "code": "MILK",
                "description": null,
                "enumCode": "MILK",
                "label": "Milk"
              },
              {
                "__typename": "Lookup",
                "code": "NONDAIRYMLK",
                "description": null,
                "enumCode": "NONDAIRYMLK",
                "label": "Milk - Non-Dairy"
              },
              {
                "__typename": "Lookup",
                "code": "SMOOTH",
                "description": null,
                "enumCode": "SMOOTH",
                "label": "Smoothie"
              },
              {
                "__typename": "Lookup",
                "code": "SODADIET",
                "description": null,
                "enumCode": "SODADIET",
                "label": "Soda - Diet"
              },
              {
                "__typename": "Lookup",
                "code": "SODAGGRALE",
                "description": null,
                "enumCode": "SODAGGRALE",
                "label": "Soda - Ginger Ale"
              },
              {
                "__typename": "Lookup",
                "code": "SODAOTHR",
                "description": null,
                "enumCode": "SODAOTHR",
                "label": "Soda - Other"
              },
              {
                "__typename": "Lookup",
                "code": "SODACOLA",
                "description": null,
                "enumCode": "SODACOLA",
                "label": "Soda - Regular"
              },
              {
                "__typename": "Lookup",
                "code": "TEA",
                "description": null,
                "enumCode": "TEA",
                "label": "Tea"
              },
              {
                "__typename": "Lookup",
                "code": "TEADECAF",
                "description": null,
                "enumCode": "TEADECAF",
                "label": "Tea - Decaf"
              },
              {
                "__typename": "Lookup",
                "code": "WATER",
                "description": null,
                "enumCode": "WATER",
                "label": "Water - Regular"
              },
              {
                "__typename": "Lookup",
                "code": "WATERSPEC",
                "description": null,
                "enumCode": "WATERSPEC",
                "label": "Water - Sparkling"
              }
            ]
          },
          {
            "__typename": "Lookups",
            "label": "Folio_options_list",
            "lookups": [
              {
                "__typename": "Lookup",
                "code": "EML",
                "description": null,
                "enumCode": "EML",
                "label": "Email"
              },
              {
                "__typename": "Lookup",
                "code": "PRT",
                "description": null,
                "enumCode": "PRT",
                "label": "Print (stop by front desk)"
              },
              {
                "__typename": "Lookup",
                "code": "FAP",
                "description": null,
                "enumCode": "FAP",
                "label": "Fapiao"
              }
            ]
          },
          {
            "__typename": "Lookups",
            "label": "Golf_interest_options_list_gpc8",
            "lookups": [
              {
                "__typename": "Lookup",
                "code": "ENTHU",
                "description": null,
                "enumCode": "ENTHU",
                "label": "Enthusiast"
              },
              {
                "__typename": "Lookup",
                "code": "CASUAL",
                "description": null,
                "enumCode": "CASUAL",
                "label": "Casual"
              },
              {
                "__typename": "Lookup",
                "code": "NOINTR",
                "description": null,
                "enumCode": "NOINTR",
                "label": "Not Interested"
              }
            ]
          },
          {
            "__typename": "Lookups",
            "label": "Spa_interest_options_list_gpc8",
            "lookups": [
              {
                "__typename": "Lookup",
                "code": "ENTHU",
                "description": null,
                "enumCode": "ENTHU",
                "label": "Enthusiast"
              },
              {
                "__typename": "Lookup",
                "code": "CASUAL",
                "description": null,
                "enumCode": "CASUAL",
                "label": "Casual"
              },
              {
                "__typename": "Lookup",
                "code": "NOINTR",
                "description": null,
                "enumCode": "NOINTR",
                "label": "Not Interested"
              }
            ]
          },
          {
            "__typename": "Lookups",
            "label": "Contact Options",
            "lookups": [
              {
                "__typename": "Lookup",
                "code": "EML",
                "description": null,
                "enumCode": "EML",
                "label": "Email"
              },
              {
                "__typename": "Lookup",
                "code": "PH",
                "description": null,
                "enumCode": "PH",
                "label": "Phone"
              },
              {
                "__typename": "Lookup",
                "code": "BOTH",
                "description": null,
                "enumCode": "BOTH",
                "label": "Both"
              },
              {
                "__typename": "Lookup",
                "code": "NC",
                "description": null,
                "enumCode": "NC",
                "label": "I prefer not to be contacted"
              }
            ]
          },
          {
            "__typename": "Lookups",
            "label": "Contact Time Options",
            "lookups": [
              {
                "__typename": "Lookup",
                "code": "MOR",
                "description": null,
                "enumCode": "MOR",
                "label": "Morning"
              },
              {
                "__typename": "Lookup",
                "code": "AFT",
                "description": null,
                "enumCode": "AFT",
                "label": "Afternoon"
              },
              {
                "__typename": "Lookup",
                "code": "EVE",
                "description": null,
                "enumCode": "EVE",
                "label": "Evening"
              }
            ]
          },
          {
            "__typename": "Lookups",
            "label": "Industry_occupation_list",
            "lookups": [
              {
                "__typename": "Lookup",
                "code": "AFS",
                "description": null,
                "enumCode": "AFS",
                "label": "Accomodation & Food Services"
              },
              {
                "__typename": "Lookup",
                "code": "AGR",
                "description": null,
                "enumCode": "AGR",
                "label": "Agriculture, Forestry, Fishing & Hunting"
              },
              {
                "__typename": "Lookup",
                "code": "AER",
                "description": null,
                "enumCode": "AER",
                "label": "Arts, Entertainment & recreation"
              },
              {
                "__typename": "Lookup",
                "code": "AVV",
                "description": null,
                "enumCode": "AVV",
                "label": "Aviation"
              },
              {
                "__typename": "Lookup",
                "code": "BA",
                "description": null,
                "enumCode": "BA",
                "label": "Business & Administration"
              },
              {
                "__typename": "Lookup",
                "code": "CON",
                "description": null,
                "enumCode": "CON",
                "label": "Construction"
              },
              {
                "__typename": "Lookup",
                "code": "EDU",
                "description": null,
                "enumCode": "EDU",
                "label": "Educational Services"
              },
              {
                "__typename": "Lookup",
                "code": "FIN",
                "description": null,
                "enumCode": "FIN",
                "label": "Finance & Insurance"
              },
              {
                "__typename": "Lookup",
                "code": "HLT",
                "description": null,
                "enumCode": "HLT",
                "label": "Healthcare"
              },
              {
                "__typename": "Lookup",
                "code": "HSP",
                "description": null,
                "enumCode": "HSP",
                "label": "Hospitality"
              },
              {
                "__typename": "Lookup",
                "code": "TEK",
                "description": null,
                "enumCode": "TEK",
                "label": "Technology"
              },
              {
                "__typename": "Lookup",
                "code": "IT",
                "description": null,
                "enumCode": "IT",
                "label": "IT Consulting"
              },
              {
                "__typename": "Lookup",
                "code": "MFG",
                "description": null,
                "enumCode": "MFG",
                "label": "Manufacturing"
              },
              {
                "__typename": "Lookup",
                "code": "MGM",
                "description": null,
                "enumCode": "MGM",
                "label": "Management Consulting"
              },
              {
                "__typename": "Lookup",
                "code": "RERL",
                "description": null,
                "enumCode": "RERL",
                "label": "Real Estate & Rental & Leasing"
              },
              {
                "__typename": "Lookup",
                "code": "TW",
                "description": null,
                "enumCode": "TW",
                "label": "Transportation & Warehousing"
              },
              {
                "__typename": "Lookup",
                "code": "WS",
                "description": null,
                "enumCode": "WS",
                "label": "Wholesale Trade/Retail"
              },
              {
                "__typename": "Lookup",
                "code": "OTHER",
                "description": null,
                "enumCode": "OTHER",
                "label": "Other"
              }
            ]
          },
          {
            "__typename": "Lookups",
            "label": "Music Options",
            "lookups": [
              {
                "__typename": "Lookup",
                "code": "CL",
                "description": null,
                "enumCode": "CL",
                "label": "Classical"
              },
              {
                "__typename": "Lookup",
                "code": "CNT",
                "description": null,
                "enumCode": "CNT",
                "label": "Country"
              },
              {
                "__typename": "Lookup",
                "code": "HH",
                "description": null,
                "enumCode": "HH",
                "label": "Hip Hop"
              },
              {
                "__typename": "Lookup",
                "code": "JZ",
                "description": null,
                "enumCode": "JZ",
                "label": "Jazz"
              },
              {
                "__typename": "Lookup",
                "code": "LT",
                "description": null,
                "enumCode": "LT",
                "label": "Latin"
              },
              {
                "__typename": "Lookup",
                "code": "POP",
                "description": null,
                "enumCode": "POP",
                "label": "Pop"
              },
              {
                "__typename": "Lookup",
                "code": "RNB",
                "description": null,
                "enumCode": "RNB",
                "label": "R&B"
              },
              {
                "__typename": "Lookup",
                "code": "RK",
                "description": null,
                "enumCode": "RK",
                "label": "Rock"
              }
            ]
          },
          {
            "__typename": "Lookups",
            "label": "Pet_options_list",
            "lookups": [
              {
                "__typename": "Lookup",
                "code": "Y",
                "description": null,
                "enumCode": "Y",
                "label": "Yes"
              },
              {
                "__typename": "Lookup",
                "code": "N",
                "description": null,
                "enumCode": "N",
                "label": "No"
              },
              {
                "__typename": "Lookup",
                "code": "NA",
                "description": null,
                "enumCode": "NA",
                "label": "Sometimes"
              }
            ]
          },
          {
            "__typename": "Lookups",
            "label": "Pet_type_list",
            "lookups": [
              {
                "__typename": "Lookup",
                "code": "DOG",
                "description": null,
                "enumCode": "DOG",
                "label": "Dog"
              },
              {
                "__typename": "Lookup",
                "code": "CAT",
                "description": null,
                "enumCode": "CAT",
                "label": "Cat"
              },
              {
                "__typename": "Lookup",
                "code": "OTHER",
                "description": null,
                "enumCode": "OTHER",
                "label": "Other"
              }
            ]
          },
          {
            "__typename": "Lookups",
            "label": "Other Events",
            "lookups": [
              {
                "__typename": "Lookup",
                "code": "AS",
                "description": null,
                "enumCode": "AS",
                "label": "Award Shows"
              },
              {
                "__typename": "Lookup",
                "code": "DN",
                "description": null,
                "enumCode": "DN",
                "label": "Dining Events"
              },
              {
                "__typename": "Lookup",
                "code": "FA",
                "description": null,
                "enumCode": "FA",
                "label": "Fashion Shows"
              },
              {
                "__typename": "Lookup",
                "code": "NT",
                "description": null,
                "enumCode": "NT",
                "label": "Networking Events"
              }
            ]
          },
          {
            "__typename": "Lookups",
            "label": "Sports List",
            "lookups": [
              {
                "__typename": "Lookup",
                "code": "BSB",
                "description": null,
                "enumCode": "BSB",
                "label": "Baseball"
              },
              {
                "__typename": "Lookup",
                "code": "BKB",
                "description": null,
                "enumCode": "BKB",
                "label": "Basketball"
              },
              {
                "__typename": "Lookup",
                "code": "CRIC",
                "description": null,
                "enumCode": "CRIC",
                "label": "Cricket"
              },
              {
                "__typename": "Lookup",
                "code": "GF",
                "description": null,
                "enumCode": "GF",
                "label": "Golf"
              },
              {
                "__typename": "Lookup",
                "code": "HOC",
                "description": null,
                "enumCode": "HOC",
                "label": "Hockey"
              },
              {
                "__typename": "Lookup",
                "code": "RAC",
                "description": null,
                "enumCode": "RAC",
                "label": "Racing"
              },
              {
                "__typename": "Lookup",
                "code": "RB",
                "description": null,
                "enumCode": "RB",
                "label": "Rugby"
              },
              {
                "__typename": "Lookup",
                "code": "SOC",
                "description": null,
                "enumCode": "SOC",
                "label": "Soccer"
              },
              {
                "__typename": "Lookup",
                "code": "TEN",
                "description": null,
                "enumCode": "TEN",
                "label": "Tennis"
              },
              {
                "__typename": "Lookup",
                "code": "FB",
                "description": null,
                "enumCode": "FB",
                "label": "U.S. Football"
              }
            ]
          },
          {
            "__typename": "Lookups",
            "label": "Pillow Types",
            "lookups": [
              {
                "__typename": "Lookup",
                "code": "F2",
                "description": "Foam pillows",
                "enumCode": "F2",
                "label": "Foam pillows"
              },
              {
                "__typename": "Lookup",
                "code": "Y2",
                "description": "Extra foam pillows",
                "enumCode": "Y2",
                "label": "Extra foam pillows"
              },
              {
                "__typename": "Lookup",
                "code": "V9",
                "description": "Extra feather pillows",
                "enumCode": "V9",
                "label": "Extra feather pillows"
              },
              {
                "__typename": "Lookup",
                "code": "NP",
                "description": "No preference",
                "enumCode": "NP",
                "label": "No preference (feather pillows standard)"
              }
            ]
          },
          {
            "__typename": "Lookups",
            "label": "Room Amenity Types",
            "lookups": [
              {
                "__typename": "Lookup",
                "code": "B5",
                "description": "Feather free Room",
                "enumCode": "B5",
                "label": "Feather free"
              },
              {
                "__typename": "Lookup",
                "code": "R4",
                "description": "Refrigerator",
                "enumCode": "R4",
                "label": "Refrigerator"
              },
              {
                "__typename": "Lookup",
                "code": "E6",
                "description": "Extra Towels",
                "enumCode": "E6",
                "label": "Extra Towels"
              },
              {
                "__typename": "Lookup",
                "code": "C2",
                "description": "Crib",
                "enumCode": "C2",
                "label": "Crib"
              },
              {
                "__typename": "Lookup",
                "code": "R1",
                "description": "Rollaway Bed",
                "enumCode": "R1",
                "label": "Rollaway Bed"
              }
            ]
          },
          {
            "__typename": "Lookups",
            "label": "Accessibility",
            "lookups": [
              {
                "__typename": "Lookup",
                "code": "A5",
                "description": "Mobility Accessible Room, Tub",
                "enumCode": "A5",
                "label": "Wheelchair-accessible room"
              }
            ]
          },
          {
            "__typename": "Lookups",
            "label": "Location Types",
            "lookups": [
              {
                "__typename": "Lookup",
                "code": "H1",
                "description": "High floor",
                "enumCode": "H1",
                "label": "High floor"
              },
              {
                "__typename": "Lookup",
                "code": "L2",
                "description": "Low floor",
                "enumCode": "L2",
                "label": "Low floor"
              },
              {
                "__typename": "Lookup",
                "code": "N1",
                "description": "Near elevator",
                "enumCode": "N1",
                "label": "Near elevator"
              },
              {
                "__typename": "Lookup",
                "code": "NP",
                "description": "No preference",
                "enumCode": "NP",
                "label": "No preference"
              }
            ]
          },
          {
            "__typename": "Lookups",
            "label": "Bed types",
            "lookups": [
              {
                "__typename": "Lookup",
                "code": "K1",
                "description": "King Bed",
                "enumCode": "K1",
                "label": "King/queen"
              },
              {
                "__typename": "Lookup",
                "code": "D4",
                "description": "2 Double beds",
                "enumCode": "D4",
                "label": "2 Double beds"
              },
              {
                "__typename": "Lookup",
                "code": "NP",
                "description": "No preference",
                "enumCode": "NP",
                "label": "No preference"
              }
            ]
          },
          {
            "__typename": "Lookups",
            "label": "Smoking Types",
            "lookups": [
              {
                "__typename": "Lookup",
                "code": "N3",
                "description": "Non-smoking",
                "enumCode": "N3",
                "label": "Non-smoking"
              },
              {
                "__typename": "Lookup",
                "code": "S7",
                "description": "Smoking",
                "enumCode": "S7",
                "label": "Smoking"
              },
              {
                "__typename": "Lookup",
                "code": "NP",
                "description": "No preference",
                "enumCode": "NP",
                "label": "No preference"
              }
            ]
          },
          {
            "__typename": "Lookups",
            "label": "Room Preference Priority Types",
            "lookups": [
              {
                "__typename": "Lookup",
                "code": "SM",
                "description": "Room Type",
                "enumCode": "SM",
                "label": "Room Type"
              },
              {
                "__typename": "Lookup",
                "code": "BT",
                "description": "Bed Type",
                "enumCode": "BT",
                "label": "Bed Type"
              },
              {
                "__typename": "Lookup",
                "code": "NP",
                "description": "No preference",
                "enumCode": "NP",
                "label": "No preference"
              }
            ]
          },
          {
            "__typename": "Lookups",
            "label": "Pet_options_list",
            "lookups": [
              {
                "__typename": "Lookup",
                "code": "Y",
                "description": null,
                "enumCode": "Y",
                "label": "Yes"
              },
              {
                "__typename": "Lookup",
                "code": "N",
                "description": null,
                "enumCode": "N",
                "label": "No"
              },
              {
                "__typename": "Lookup",
                "code": "NA",
                "description": null,
                "enumCode": "NA",
                "label": "Sometimes"
              }
            ]
          }
        ]
      }
    }
    """
}
