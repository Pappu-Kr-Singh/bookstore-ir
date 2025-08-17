<?xml version="1.0" encoding="UTF-8" ?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0" xmlns="http://www.w3.org/1999/xhtml">
    <xsl:output method="xml" indent="yes"/>
    <xsl:output doctype-public="-//W3C//DTD XHTML 1.0 Strict//EN"/>
    <xsl:output doctype-system="http://www.w3.org/TR/xhtml1/DTD/xhtml1-strict.dtd"/>
    <xsl:include href="bottom.xsl"/>
    
    <xsl:template match="/">
        <html xmlns="http://www.w3.org/1999/xhtml" xml:lang="en" lang="en">
            <head>
                <style type="text/css" media="all"> @import "style.css";</style>
                <title>
                    <xsl:value-of select="/error/title"/>
                </title>
                <meta http-equiv="Content-Type" content="text/html; charset= ISO-8859-1"/>
            </head>
            <body>
                <p classname="error">Error</p>
                <p classname="errornote">
                    <xsl:value-of select="/error/message"/>
                </p>
                
                <ul>
                <xsl:for-each select="/error/errormessage">
                    <li><xsl:value-of select="."/></li>
                </xsl:for-each>
                </ul>
                <xsl:call-template name="copyright"/>
            </body>
        </html>
    </xsl:template>
</xsl:stylesheet>