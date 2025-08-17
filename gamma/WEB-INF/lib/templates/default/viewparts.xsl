<?xml version="1.0" encoding="UTF-8" ?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0" xmlns="http://www.w3.org/1999/xhtml">
    <xsl:output method="xml" indent="yes"/>
    <xsl:output doctype-public="-//W3C//DTD XHTML 1.0 Strict//EN"/>
    <xsl:output doctype-system="http://www.w3.org/TR/xhtml1/DTD/xhtml1-strict.dtd"/>
    <xsl:include href="../bottom.xsl"/>
    <xsl:include href="../left.xsl"/>
    <xsl:include href="../top.xsl"/>
    <xsl:include href="../attributelink.xsl"/>
    
    <xsl:template match="/worldrecords/worldrecord/staticattributes/*">
        <xsl:if test="./@description!=''">
            <tr>
                <td>
                    <xsl:value-of select="./@description"/>
                </td>
                <td>
                    <xsl:call-template name="attributelink">
                        <xsl:with-param name="link" select=".">
                        </xsl:with-param>
                    </xsl:call-template>
                </td>
            </tr>
        </xsl:if>
    </xsl:template>
    
    <xsl:template match="/">
        <html xmlns="http://www.w3.org/1999/xhtml" xml:lang="en" lang="en">
            <head>
                <style type="text/css" media="all"> @import "style.css";</style>
                <title>
                    <xsl:value-of select="/worldrecords/worldrecord/name"/>
                </title>
                <meta http-equiv="Content-Type" content="text/html; charset= ISO-8859-1"/>
            </head>
            <body>
                <xsl:call-template name="header">
                <xsl:with-param name="output-information" select="/worldrecords/output-information"/>
                </xsl:call-template>
                
                <xsl:call-template name="leftmargin">
                <xsl:with-param name="output-information" select="/worldrecords/output-information"/>
                </xsl:call-template>
                
                <div class="center">
                    <p>
                        <xsl:value-of select="/worldrecords/worldrecord/name"/><xsl:text> </xsl:text>
                        <xsl:value-of select="/worldrecords/worldrecord/description"/>
                        <xsl:text>  </xsl:text>
                        <xsl:element name="a">
                            <xsl:attribute name="href">repository?id=<xsl:value-of select="/worldrecords/worldrecord/id"/>&amp;tableid=<xsl:value-of select="/worldrecords/worldrecord/tableid"/>&amp;xml=true
                            </xsl:attribute>
                                XML View
                        </xsl:element>
                    </p>
                    <table>
                        <tr>
                            <td class="tableheading">Attribute</td>
                            <td class="tableheading">Value</td>
                        </tr>
                        <xsl:apply-templates select="/worldrecords/worldrecord/staticattributes/*"/>
                    </table>
                </div>
            </body>
        </html>
    </xsl:template>
</xsl:stylesheet>
