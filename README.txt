PARABANK AUTOMATION v2  (Selenium + TestNG + Maven, Java 17)
==============================================================

Kya karta hai
-------------
https://parabank.parasoft.com/parabank pe 42 tests chalata hai:
Register, Login, Forgot login, Accounts Overview, Open Account, Transfer,
Bill Pay, Find Transactions, Update Profile, Request Loan, public pages.

Har test khud naya unique user banata hai (username/SSN random), isliye
"username already exists" kabhi nahi aata. Kuch pehle se banana nahi padta.

Kaise chalana hai (IntelliJ)
----------------------------
1. Zip ko Extract All karo (path mat badlo, seedha Extract).
2. IntelliJ > Open > extract hua folder (jisme pom.xml dikhe) > OK > Trust Project.
3. Maven apne aap load hoga (neeche progress dikhega, wait karo).
4. File > Project Structure > SDK = Java 17.
5. Left me testng.xml pe right-click > Run 'testng.xml'.

Command line se: run-tests.bat pe double-click, ya
    mvn clean test
Browser dikhaye bina:  mvn clean test -Dheadless=true

Fail hone par
-------------
Console me URL + page ka text chhapta hai, aur screenshot yaha milta hai:
    target\screenshots
Har fail hue test ko ek baar apne aap dobara try karta hai (public site slow ho sakti hai).

Settings (optional): -Dheadless=true  -Dbrowser=chrome|edge|firefox  -Dretry=1  -Dtimeout=30
