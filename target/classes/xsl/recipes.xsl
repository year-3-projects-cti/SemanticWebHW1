<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="2.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">

    <xsl:param name="userSkillLevel" select="''"/>
    <xsl:output method="html" indent="yes" omit-xml-declaration="yes"/>

    <xsl:template match="/">
        <table class="table table-bordered table-hover align-middle">
            <thead class="table-dark">
                <tr>
                    <th scope="col">#</th>
                    <th scope="col">Title</th>
                    <th scope="col">Cuisine Types</th>
                    <th scope="col">Difficulty Level</th>
                </tr>
            </thead>
            <tbody>
                <xsl:apply-templates select="recipes/recipe"/>
            </tbody>
        </table>
    </xsl:template>

    <xsl:template match="recipe">
        <xsl:variable name="bgStyle">
            <xsl:choose>
                <xsl:when test="difficultyLevel = $userSkillLevel">background-color: #fff3cd;</xsl:when>
                <xsl:otherwise>background-color: #d1eddd;</xsl:otherwise>
            </xsl:choose>
        </xsl:variable>
        <tr style="{$bgStyle}">
            <td><xsl:value-of select="@id"/></td>
            <td><strong><xsl:value-of select="title"/></strong></td>
            <td>
                <span class="badge bg-secondary me-1"><xsl:value-of select="cuisineTypes/cuisineType[1]"/></span>
                <span class="badge bg-secondary"><xsl:value-of select="cuisineTypes/cuisineType[2]"/></span>
            </td>
            <td><xsl:value-of select="difficultyLevel"/></td>
        </tr>
    </xsl:template>

</xsl:stylesheet>
