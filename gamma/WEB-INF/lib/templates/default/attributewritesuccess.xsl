<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0" xmlns="http://www.w3.org/1999/xhtml">
    <xsl:output method="xml" indent="yes"/>
    <xsl:output doctype-public="-//W3C//DTD XHTML 1.0 Strict//EN"/>
    <xsl:output doctype-system="http://www.w3.org/TR/xhtml1/DTD/xhtml1-strict.dtd"/>
    <xsl:include href="../javascript.xsl"/>
    
    <xsl:template match="/">
        <html xmlns="http://www.w3.org/1999/xhtml" xml:lang="en" lang="en">
            <head>
                <style type="text/css" media="all"> @import "style.css";</style>
                <title>Attribute Changed</title>
                <meta http-equiv="Content-Type" content="text/html; charset= ISO-8859-1"/>
                <SCRIPT LANGUAGE="JavaScript">
                    <xsl:call-template name="closewindow"/>
                </SCRIPT>
                
            </head>
            <body>
                <p>Attribute saved successfully. This function needs to proof what happens when a bad attribute is generate.
                </p>
                <form name="closeform">
                    <input onClick="closeWindow();" value="Close" type="button" />
                </form>
            </body>
        </html>
    </xsl:template>
</xsl:stylesheet>

