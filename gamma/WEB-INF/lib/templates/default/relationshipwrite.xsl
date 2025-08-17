<?xml version="1.0" encoding="UTF-8" ?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0" xmlns="http://www.w3.org/1999/xhtml">
    <xsl:output method="xml" indent="yes"/>
    <xsl:output doctype-public="-//W3C//DTD XHTML 1.0 Strict//EN"/>
    <xsl:output doctype-system="http://www.w3.org/TR/xhtml1/DTD/xhtml1-strict.dtd"/>
    <xsl:include href="../bottom.xsl"/>
    <xsl:include href="../left.xsl"/>
    <xsl:include href="../top.xsl"/>
    <xsl:include href="../relationshippage.xsl"/>
    <xsl:include href="../attributeedit.xsl"/>
    
    <xsl:template match="/relationships/relationship/displayfields">
        <xsl:for-each select="field">
            <td class="tableheading">
                <xsl:value-of select="."/>
            </td>
        </xsl:for-each>
    </xsl:template>
        
    <xsl:template match="/relationships/relationship">
        <xsl:apply-templates select="relatives/*">
            <xsl:sort select="name"/>
        </xsl:apply-templates>
    </xsl:template>
    
    <xsl:template match="relatives/*">
            <tr>
                <td>
                    <a><xsl:attribute name="href">relativeview?id=<xsl:value-of select="./@relativeid"/></xsl:attribute>
                    <xsl:value-of select="name"/></a>
                </td>
                <td>
                    <a><xsl:attribute name="href">relativeview?id=<xsl:value-of select="./@relativeid"/></xsl:attribute>
                    <xsl:value-of select="description"/></a>
                </td>
                <xsl:for-each select="columns/column">
                    <td>
                        <xsl:call-template name="attributelink">
                            <xsl:with-param name="link" select="."/>
                            <xsl:with-param name="type" select="'ratt'"/>
                            <xsl:with-param name="recordid" select="/relatives/relativerecord/id"/>
                            <xsl:with-param name="recordid" select="/relatives/relativerecord/id"/>
                        </xsl:call-template>
                    </td>
                </xsl:for-each>
            </tr>
    </xsl:template>
    
    <xsl:template match="/">
        <html xmlns="http://www.w3.org/1999/xhtml" xml:lang="en" lang="en">
            <head>
                <style type="text/css" media="all"> @import "style.css";</style>
                <title>
                    <xsl:value-of select="/relationships/relationship/relator"/>
                    <xsl:text> of </xsl:text>
                    <xsl:value-of select="/relationships/relationship/relatee"/>
                </title>
                <meta http-equiv="Content-Type" content="text/html; charset= ISO-8859-1"/>
            </head>
            <body>
                <xsl:call-template name="header">
                <xsl:with-param name="output-information" select="/relationships/output-information"/>
                </xsl:call-template>
                
                <xsl:call-template name="leftmargin">
                <xsl:with-param name="output-information" select="/relatives/output-information"/>
                </xsl:call-template>
                                    
                <div class="center">
                    <xsl:value-of select="/relationships/relationship/relator"/>
                    <xsl:text> of </xsl:text>
                    <xsl:value-of select="/relationships/relationship/relatee"/>
                    
                    <xsl:text> </xsl:text>
                    <xsl:element name="a">
                        <xsl:attribute name="href">relationship?id=<xsl:value-of select="/relationships/relationship/id"/>&amp;<xsl:value-of select="/relationships/relationship/page/number"/>
                        </xsl:attribute>
                        Stop Editing
                    </xsl:element>
                    
                    <xsl:text> </xsl:text>
                    <xsl:element name="a">
                        <xsl:attribute name="href">relationship?id=<xsl:value-of select="/relationships/relationship/id"/>&amp;<xsl:value-of select="/relationships/relationship/page/number"/>
                        </xsl:attribute>
                        Add Relative
                    </xsl:element>
                    
                    <xsl:text> </xsl:text>
                    <xsl:element name="a">
                        <xsl:attribute name="href">relationship?id=<xsl:value-of select="/relationships/relationship/id"/>&amp;<xsl:value-of select="/relationships/relationship/page/number"/>
                        </xsl:attribute>
                        Delete Relative
                    </xsl:element>
                    
                    <xsl:text> </xsl:text>
                    <xsl:element name="a">
                        <xsl:attribute name="href">relationship?id=<xsl:value-of select="/relationships/relationship/id"/>&amp;<xsl:value-of select="/relationships/relationship/page/number"/>
                        </xsl:attribute>
                        Add Display Column
                    </xsl:element>
                    
                    <xsl:text> </xsl:text>
                    <xsl:element name="a">
                        <xsl:attribute name="href">relationship?id=<xsl:value-of select="/relationships/relationship/id"/>&amp;<xsl:value-of select="/relationships/relationship/page/number"/>
                        </xsl:attribute>
                        Add Relatee
                    </xsl:element>
                
                    <xsl:call-template name="relationshippage"/>
                    <table>
                        <tr>
                            <td class="tableheading">Name</td>
                            <td class="tableheading">Description</td>
                            <xsl:apply-templates select="/relationships/relationship/displayfields"/>
                        </tr>
                        <xsl:apply-templates select="/relationships/relationship"/>
                    </table>
                </div>
                <xsl:call-template name="copyright"/>
            </body>
        </html>
    </xsl:template>
</xsl:stylesheet>
