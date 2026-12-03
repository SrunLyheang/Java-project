# Certificates:
Style 1:
```sh
mvn exec:java -Dexec.args="samples/cert/style1/index.html samples/cert/style1/config.toml"
```

Style 2:
```sh
mvn exec:java -Dexec.args="samples/cert/style2/index.html samples/cert/style2/config.toml"
```

With CSV
```sh
mvn exec:java -Dexec.args="samples/cert/style2/index.html samples/cert/style2/config.toml samples/cert/style2/achievements.csv"
```

# Form:
Style 1:
```sh
mvn exec:java -Dexec.args="samples/form/style1/index.html samples/form/style1/config.toml"
```

You may want to seed the data first.
```sh
python3 samples/form/style1/populate.py
```

With CSV
```sh
mvn exec:java -Dexec.args="samples/form/style1/index.html samples/form/style1/config.toml samples/form/style1/form.csv"
```

