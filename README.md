# PDF Engine
This is a java project with 3 members:
- BE Sovannarith
- SRUN Lyheang
- SUN Chanmengly

## User Flow
1. Create your own HTML and Configurations which uses TOML! Then run the code.

To run the code:
```sh
mvn exec:java -Dexec.args="<your-html-path> <your-toml-path> <your-csv-path>[OPTIONAL]"
```

To get help with configurations, refer to [Configurations](#Creating-your-own-TOML)

## Technical Flow
1. Convert the Scanner input to HTML tag
2. HTML tag to PDF
3. Create PDF!

# Creating your own TOML
This section will guide you on how to create your own TOML configurations suitable for your own HTML.

## Details
This configuration allows you to:
- Create your own variable with your own REGEX format
- Add test for your own variable
- Freely decide what is needed for your HTML

## Configurations
Example:
```toml
[[input]] # Starts declaring your first input
variable = "{{name}}" # This must be inside of {{}} and name is now the variable for this input *REQUIRED*
regex = "^[A-Za-z]*" # This regex means that this name will only have characters
type = "String" # This is your format type for this variable
optional = false # if true, you can simply ENTER to skip it

[[input]] # Starts declaring your second input
variable = "{{age}}" # This must be inside of {{}} and name is now the variable for this input *REQUIRED*
regex = "^(\d+)" # only takes digits
type = "String" # It's still a string
optional = true

    # If you want to test this input
    # If this fails, the program will quit and tell you what fails
    [[input.test]]
    cases = ["10", "2", "465", "fail"]
    result = [true, true, true, false]
```

> [!NOTE]
> To declare an input variable, make sure it exists in your HTML and it also has {{name}}, etc <br>
> This configuration is case-sensitive.

### Tables
- input

|key|types|default|options|required|
|:----:|:----:|:----:|:----:|:----:|
|variable|string|none|none|yes|
|regex|string|".*"|none|no|
|type|string|"string"|"string" or "date MM/dd, uuuu"|no|
|optional|bool|false|none|no|


> [!NOTE]
> If type is date, you can freely switch around the MM, dd, and uuuu (this is year)

- input.test (Optional)

|key|types|default|options|required|
|:----:|:----:|:----:|:----:|:----:|
|cases|list|none|none|yes|
|result|list|none|none|yes|


# CSV file
A CSV file in the arguments allow you to do batch processing.

The program evaluates the CSV field with the TOML then create it one by one.

If the program fail to create one of them, all would fail and an error would occur!

