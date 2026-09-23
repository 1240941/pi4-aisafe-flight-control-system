package eapli.aicontrol.weatherdatamanagement.imports;

import java.nio.file.Path;

public interface WeatherImportParser {
    WeatherParseOutcome parse(Path filePath);
}
