<?xml version="1.0" encoding="UTF-8" ?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0" xmlns="http://www.w3.org/1999/xhtml">
    <xsl:output method="xml" indent="yes"/>
    <xsl:output doctype-public="-//W3C//DTD XHTML 1.0 Strict//EN"/>
    <xsl:output doctype-system="http://www.w3.org/TR/xhtml1/DTD/xhtml1-strict.dtd"/>
    <xsl:include href="../bottom.xsl"/>
    <xsl:include href="../left.xsl"/>
    <xsl:include href="../top.xsl"/>
    <xsl:include href="../attributelink.xsl"/>
    
    <xsl:template match="/relatives/relativerecord/worldrecord/staticattributes/*">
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
    
    <xsl:template match="/relatives/relativerecord/relationshipattributes/*">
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
                    <xsl:value-of select="/relatives/relativerecord/worldrecord/name"/>
                </title>
                <meta http-equiv="Content-Type" content="text/html; charset= ISO-8859-1"/>
            </head>
            <body>
                <xsl:call-template name="header">
                <xsl:with-param name="output-information" select="/relatives/output-information"/>
                </xsl:call-template>
                
                <xsl:call-template name="leftmargin">
                <xsl:with-param name="output-information" select="/relatives/output-information"/>
                </xsl:call-template>
                
                <div class="center">
                    <xsl:value-of select="/relatives/relativerecord/worldrecord/name"/>
                    <xsl:text> </xsl:text>
                    <xsl:value-of select="/relatives/relativerecord/worldrecord/description"/>
                    <xsl:text> </xsl:text>
                    <xsl:element name="a">
                        <xsl:attribute name="href">relativewrite?id=<xsl:value-of select="/relatives/relativerecord/id"/>
                        </xsl:attribute>
                        Edit
                    </xsl:element>
                    
                    <xsl:text> - </xsl:text>
                    <xsl:element name="a">
                        <xsl:attribute name="href">relativeview?id=<xsl:value-of select="/relatives/relativerecord/id"/>&amp;xml=true
                        </xsl:attribute>
                        XML View
                    </xsl:element>
                    
                    <br>
                        <br>
                        <xsl:value-of select="/relatives/relativerecord/worldrecord/address/address1"/>
                        <xsl:value-of select="/relatives/relativerecord/worldrecord/address/address2"/>
                        <xsl:value-of select="/relatives/relativerecord/worldrecord/address/building"/>
                        </br>
                        <br>
                        <xsl:value-of select="/relatives/relativerecord/worldrecord/address/street"/>
                        </br>
                        <br>
                        <xsl:value-of select="/relatives/relativerecord/worldrecord/address/city"/>
                        <xsl:value-of select="/relatives/relativerecord/worldrecord/address/state"/>,
                        <xsl:value-of select="/relatives/relativerecord/worldrecord/address/zip"/>
                        </br>
                        <xsl:value-of select="/relatives/relativerecord/worldrecord/address/country"/>
                    </br>
                
                    <table>
                        <tr>
                            <td class="tablemaincell">
                                <table>
                                    <caption>Characteristics</caption>
                                    <tr>
                                        <td class="tableheading">Attribute</td>
                                        <td class="tableheading">Value</td>
                                    </tr>
                                    <xsl:apply-templates select="/relatives/relativerecord/worldrecord/staticattributes/*">
                                        <xsl:sort select="./@description"/>
                                    </xsl:apply-templates>
                                </table>
                            </td>
                            <td class="tablemaincell">
                                <table>
                                    <caption>Attributes</caption>
                                    <tr>
                                        <td class="tableheading">Attribute</td>
                                        <td class="tableheading">Value</td>
                                    </tr>
                                    <xsl:apply-templates select="/relatives/relativerecord/relationshipattributes/*">
                                        <xsl:sort select="./@description"/>
                                    </xsl:apply-templates>
                                </table>
                            </td>
                        </tr>
                    </table>
                </div>
                
                <xsl:call-template name="copyright"/>
            </body>
        </html>
    </xsl:template>
</xsl:stylesheet>
