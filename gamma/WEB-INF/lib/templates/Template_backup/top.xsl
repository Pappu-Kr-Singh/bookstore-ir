<?xml version="1.0" encoding="UTF-8" ?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0" xmlns="http://www.w3.org/1999/xhtml">
    <xsl:template name="header">
    <xsl:param name="output-information" />
    <p class="headerleft">Welcome to the web version of Steps 
        <span class="headerright">
            <xsl:value-of select="$output-information/user/relativerecord/worldrecord/name"/>
            <xsl:text> </xsl:text>
            <xsl:value-of select="$output-information/user/relativerecord/worldrecord/description"/>
        </span>
    </p>
    </xsl:template>
</xsl:stylesheet>
