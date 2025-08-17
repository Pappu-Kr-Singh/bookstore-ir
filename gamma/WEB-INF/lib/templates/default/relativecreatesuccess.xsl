<?xml version="1.0" encoding="UTF-8" ?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0" xmlns="http://www.w3.org/1999/xhtml">
    <xsl:output method="xml" indent="yes"/>
    <xsl:output doctype-public="-//W3C//DTD XHTML 1.0 Strict//EN"/>
    <xsl:output doctype-system="http://www.w3.org/TR/xhtml1/DTD/xhtml1-strict.dtd"/>
    <xsl:include href="../bottom.xsl"/>
    
    <xsl:template match="/">
        <html xmlns="http://www.w3.org/1999/xhtml" xml:lang="en" lang="en">
            <head>
                <style type="text/css" media="all"> @import "style.css";</style>
                <title>
                    Relative Added
                </title>
                <meta http-equiv="Content-Type" content="text/html; charset= ISO-8859-1"/>
            </head>
            <body>
                <p>Successfully added the record <a href="relativeview?id={response/relativerecord/id}"><xsl:value-of select="/response/relativerecord/worldrecord/name"/><xsl:text> </xsl:text><xsl:value-of select="/response/relativerecord/worldrecord/description"/></a> to the relationship <a href="relationship?id={/response/relationships/relationship/id}&amp;page=0&amp;relativeid={response/relativerecord/id}"><xsl:value-of select="/response/relationships/relationship/relator"/> of <xsl:value-of select="/response/relationships/relationship/relatee"/></a></p>
                <p>
                    <ul>
                        <xsl:for-each select="/response/success/description">
                            <li><xsl:value-of select="."/></li>
                        </xsl:for-each>
                    </ul>
                </p>
                <p>
                    <ul>
                        <xsl:for-each select="/response/failed/description">
                            <li><xsl:value-of select="."/></li>
                        </xsl:for-each>
                    </ul>
                </p>
                <xsl:call-template name="copyright"/>
            </body>
        </html>
    </xsl:template>
</xsl:stylesheet>