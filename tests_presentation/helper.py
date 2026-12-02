import time
from selenium import webdriver
from selenium.webdriver.chrome.service import Service as ChromeService
from webdriver_manager.chrome import ChromeDriverManager
from selenium.webdriver.common.by import By
from selenium.webdriver.support.ui import WebDriverWait
from selenium.webdriver.support import expected_conditions as EC
from selenium.webdriver.support.ui import Select

def get_driver():
    options = webdriver.ChromeOptions()
    options.add_argument("--start-maximized")
    options.add_argument("--start-maximized")
    options.add_argument("--start-maximized")
    # options.add_argument("--start-maximized")
    options.add_experimental_option("excludeSwitches", ["enable-automation"])
    options.add_experimental_option('useAutomationExtension', False)
    
    # Try using Safari if Chrome is not installed
    try:
        driver = webdriver.Chrome(service=ChromeService(ChromeDriverManager().install()), options=options)
    except:
        driver = webdriver.Safari()
        driver.maximize_window()
        
    driver.implicitly_wait(10)
    return driver

def slow_click(driver, element, sleep_time=1.5):
    driver.execute_script("arguments[0].scrollIntoView({behavior: 'smooth', block: 'center'});", element)
    time.sleep(0.5)
    element.click()
    time.sleep(sleep_time)

def slow_type(element, text, sleep_time=0.5):
    element.clear()
    time.sleep(0.1)
    element.send_keys(text)
    time.sleep(sleep_time)
