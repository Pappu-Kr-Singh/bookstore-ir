<?xml version="1.0" encoding="UTF-8" ?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0" xmlns="http://www.w3.org/1999/xhtml">
    <xsl:include href="attributeedit.xsl"/>
    
    <xsl:template match="staticattributes/*">
        <xsl:if test="./@description!=''">
            <tr>
                <td>
                    <xsl:value-of select="./@description"/>
                </td>
                <td>
                    <xsl:call-template name="attributelink">
                        <xsl:with-param name="link" select="."/>
                        <xsl:with-param name="type" select="'satt'"/>
                        <xsl:with-param name="recordid" select="/relatives/relativerecord/worldrecord/id"/>
                        <xsl:with-param name="tableid" select="/relatives/relativerecord/worldrecord/tableid"/>
                        <xsl:with-param name="linkid" select="/relatives/relativerecord/worldrecord/linkid"/>
                    </xsl:call-template>
                </td>
            </tr>
        </xsl:if>
    </xsl:template>
    
    <xsl:template match="relationshipattributes/*">
        <xsl:if test="./@description!=''">
            <tr>
                <td>
                    <xsl:value-of select="./@description"/>
                </td>
                <td>
                    <xsl:call-template name="attributelink">
                        <xsl:with-param name="link" select="."/>
                        <xsl:with-param name="type" select="'ratt'"/>
                        <xsl:with-param name="recordid" select="/relatives/relativerecord/id"/>
                        <xsl:with-param name="tableid" select="/relatives/relativerecord/worldrecord/tableid"/>
                        <xsl:with-param name="linkid" select="/relatives/relativerecord/worldrecord/linkid"/>
                    </xsl:call-template>
                </td>
            </tr>
        </xsl:if>
    </xsl:template>
    
    <xsl:template name="staticattributes">
        <xsl:param name="list"/>
        <xsl:apply-templates select="$list/staticattributes/*">
            <xsl:sort select="./@description"/>
        </xsl:apply-templates>
    </xsl:template>
    
    <xsl:template name="relationshipattributes">
        <xsl:param name="list"/>
        <xsl:apply-templates select="$list/relationshipattributes/*">
            <xsl:sort select="./@description"/>
        </xsl:apply-templates>
    </xsl:template>
</xsl:stylesheet>
