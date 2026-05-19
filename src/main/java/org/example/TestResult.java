package org.example;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TestResult {
    public String osName;
    public String browserName;
    public String testTime;
    public String pageTitle;
    public boolean pageLoaded;
    public boolean success;
    public List<String> errors = new ArrayList<>();
    public List<String> warnings = new ArrayList<>();
    public List<String> screenshotPaths = new ArrayList<>();
    public Map<String, String> responsiveTests = new HashMap<>();
}