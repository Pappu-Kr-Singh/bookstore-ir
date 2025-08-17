<?xml version="1.0" encoding="UTF-8" ?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0" xmlns="http://www.w3.org/1999/xhtml">
    <xsl:output method="xml" indent="yes"/>
    <xsl:output doctype-public="-//W3C//DTD XHTML 1.0 Strict//EN"/>
    <xsl:output doctype-system="http://www.w3.org/TR/xhtml1/DTD/xhtml1-strict.dtd"/>
    <xsl:include href="../bottom.xsl"/>
    <xsl:include href="../left.xsl"/>
    <xsl:include href="../top.xsl"/>

    <xsl:template match="/">
        <html xmlns="http://www.w3.org/1999/xhtml" xml:lang="en" lang="en">
            <head>
                <style type="text/css" media="all"> @import "style.css";</style>
                <title>
                    New <xsl:value-of select="/transactioncreate/transactionsetup/relativerecord/worldrecord/name"/>
                </title>
                <meta http-equiv="Content-Type" content="text/html; charset= ISO-8859-1"/>
                <SCRIPT LANGUAGE="JavaScript">
                    function startTransaction(){
                        window.location="transactionheadercreate?typeid="+<xsl:value-of select="/*/lastparameters/typeid"/>;
                    }
                </SCRIPT>
            </head>
            <body>
                <xsl:call-template name="header">
                <xsl:with-param name="output-information" select="/transactioncreate/output-information"/>
                </xsl:call-template>
                
                <xsl:call-template name="leftmargin">
                <xsl:with-param name="output-information" select="/transactioncreate/output-information"/>
                </xsl:call-template>
                
                <div class="center">
                    <p>
                        Create <xsl:value-of select="/transactioncreate/transactionsetup/relativerecord/worldrecord/name"/>
                        <xsl:text> </xsl:text>
                        <xsl:element name="a">
                            <xsl:attribute name="href">transactionheadercreate?typeid=<xsl:value-of select="/transactioncreate/lastparameters/typeid"/>&amp;xml=true&amp;showtemplate=true
                            </xsl:attribute>
                            XML
                        </xsl:element>
                    </p>
                    <form method="post">
                        <input type="text" name="description"/>
                        <input type="button" name="Start" value="Start" onclick="startTransaction()"/>
                    </form>
                </div>
                <xsl:call-template name="copyright"/>
            </body>
        </html>
    </xsl:template>
</xsl:stylesheet>
