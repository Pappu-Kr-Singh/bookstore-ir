<?xml version="1.0" encoding="UTF-8" ?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0" xmlns="http://www.w3.org/1999/xhtml">
    <xsl:output method="xml" indent="yes"/>
    <xsl:output doctype-public="-//W3C//DTD XHTML 1.0 Strict//EN"/>
    <xsl:output doctype-system="http://www.w3.org/TR/xhtml1/DTD/xhtml1-strict.dtd"/>
    <xsl:include href="../bottom.xsl"/>
    <xsl:include href="../javascript.xsl"/>
    <xsl:include href="../repositorytable.xsl"/>
    
    <xsl:template match="/">
        <html xmlns="http://www.w3.org/1999/xhtml" xml:lang="en" lang="en">
            <head>
                <style type="text/css" media="all"> @import "style.css";</style>
                <title>
                    Project selection
                </title>
                <meta http-equiv="Content-Type" content="text/html; charset= ISO-8859-1"/>
                <SCRIPT LANGUAGE="JavaScript">
                    <xsl:call-template name="closewindow"/>
                    <xsl:call-template name="savevalues"/>
                </SCRIPT>
            </head>
            <body>
                Select a list of projects from the list below:
                <br/>
                <p><a> <xsl:attribute name="href">repositorytable?tableid=<xsl:value-of select="/worldrecords/worldrecord/tableid"/></xsl:attribute>All</a> - <a> <xsl:attribute name="href">repositorytable?tableid=<xsl:value-of select="/worldrecords/worldrecord/tableid"/>&amp;root=true</xsl:attribute>Root</a></p>
                
                <form name="selection">
                    <xsl:call-template name="repositorytable">
                        <xsl:with-param name="records" select="/worldrecords/worldrecord"></xsl:with-param>
                        <xsl:with-param name="editmode" select="'false'"></xsl:with-param>
                        <xsl:with-param name="linktoparent" select="'true'"></xsl:with-param>
                    </xsl:call-template>
                    <input type="button" name="Okay" value="Okay" onClick="saveValues(this.form)"/>
                    <input type="button" name="Close" value="Close" onclick="closeWindow()"/>
                </form>
                <xsl:call-template name="copyright"/>
            </body>
        </html>
    </xsl:template>
</xsl:stylesheet>
